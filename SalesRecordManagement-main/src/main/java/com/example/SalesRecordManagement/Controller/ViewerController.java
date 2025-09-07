package com.example.SalesRecordManagement.Controller;

import com.example.SalesRecordManagement.DTO.ViewerProfile;
import com.example.SalesRecordManagement.DTOResponse.*;
import com.example.SalesRecordManagement.Entity.Customer;
import com.example.SalesRecordManagement.Entity.Report;
import com.example.SalesRecordManagement.Entity.Users;
import com.example.SalesRecordManagement.Repository.CustomerRepository;
import com.example.SalesRecordManagement.Repository.UsersRepository;
import com.example.SalesRecordManagement.Service.AdminService;
import com.example.SalesRecordManagement.Service.AnalystService;
import com.example.SalesRecordManagement.Service.CustomerService;
import com.example.SalesRecordManagement.Service.ViewerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/viewer")
public class ViewerController {
    @Autowired
    private ViewerService viewerService;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private AnalystService analystService;
    @Autowired
    private AdminService adminService;

    @GetMapping("/profile/{userId}")
    public ViewerProfile getViewerProfile(@PathVariable UUID userId){
        return viewerService.getViewerProfile(userId);
    }
    @PostMapping("/profile/{userId}")
    public String viewerProfile(@PathVariable UUID userId, @RequestBody ViewerProfile viewerProfile){
        return viewerService.addProfile(viewerProfile,userId);
    }

    @PutMapping("/editProfile/{userId}")
    public ResponseEntity<Map<String, String>> editProfile(@PathVariable UUID userId, @RequestBody ViewerProfile viewerProfile){
        viewerService.updateProfile(viewerProfile,userId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Viewer Profile Updated Successfully!");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/top-companies")
    public ResponseEntity<List<CompanyProfitResponse>> getTopCompanies(){
        return ResponseEntity.ok(viewerService.getTopCompaniesByProfit());

    }

    @GetMapping("/company-list")
    public ResponseEntity<CompanyList> getCompanyList(){
        return ResponseEntity.ok(adminService.getCompanyList());
    }
    @GetMapping("/product-list")
    public ResponseEntity<ProductList> getProductList(){
        return ResponseEntity.ok(adminService.getProductList());
    }

    @GetMapping("/company/{name}")
    public ResponseEntity<CompanyResponse> getCompanyByName(@PathVariable String name) {
        return ResponseEntity.ok(viewerService.getCompanyDetailsWithProducts(name));
    }

    @GetMapping("/customer/{id}")
    public CustomerProfileResponse profile(@PathVariable UUID id){
        Customer customer = customerRepository.findById(id).orElseThrow();
        return customerService.getCustomerProfile(customer);
    }

    @GetMapping("/sale-by-company/{companyName}")
    public List<ProductSalesResponse> topProduct(@PathVariable String companyName){
        return customerService.getTopProductsByCompany(companyName);
    }

    @GetMapping("/sale-by-product/{productName}")
    public List<ProductSalesReportResponse> getSalesReport(@PathVariable String productName){
        return customerService.getSalesReportByProduct(productName);
    }

    @GetMapping("/sale-by-region/{region}")
    public List<ProductSalesReportResponse> getSalesReportByRegion(@PathVariable String region){
        return analystService.getSalesReportByRegion(region);
    }

    @GetMapping("/getReports")
    public ResponseEntity<List<ReportDetails>> getAllReports(){
        return ResponseEntity.ok(analystService.getAllReportDetails());
    }

    @GetMapping("/products/{productId}/recent-sales")
    public ResponseEntity<List<ProductSalesReportResponse>> getRecentSales(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "3") int limit) {

        return ResponseEntity.ok(customerService.getRecentSalesByProduct(productId, limit));
    }
    @GetMapping("/export/{reportName}/username/{username}")
    public ResponseEntity<byte[]> exportReport(@PathVariable String reportName,@PathVariable String username) throws IOException {
        Users user = usersRepository.findByUsername(username);
        String action = "exported";
        Report report = analystService.getReportByName(reportName,user,action);

        String jsonContent = report.getQueryConfig().toString();

        byte[] content = jsonContent.getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", reportName + ".json");

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

}
