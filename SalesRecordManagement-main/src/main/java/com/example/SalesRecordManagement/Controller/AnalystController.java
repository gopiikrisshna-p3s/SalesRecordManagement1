package com.example.SalesRecordManagement.Controller;

import com.example.SalesRecordManagement.DTO.AnalystProfile;
import com.example.SalesRecordManagement.DTO.ReportRequest;
import com.example.SalesRecordManagement.DTOResponse.*;
import com.example.SalesRecordManagement.Entity.Report;
import com.example.SalesRecordManagement.Entity.Users;
import com.example.SalesRecordManagement.Repository.ReportRepository;
import com.example.SalesRecordManagement.Repository.UsersRepository;
import com.example.SalesRecordManagement.Service.AdminService;
import com.example.SalesRecordManagement.Service.AnalystService;
import com.example.SalesRecordManagement.Service.CustomerService;
import com.example.SalesRecordManagement.Service.ViewerService;
import org.apache.catalina.User;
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
@RequestMapping("/analyst")
public class AnalystController {
    @Autowired
    private CustomerService customerService;
    @Autowired
    private AnalystService analystService;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private ReportRepository reportRepository;
    @Autowired
    private ViewerService viewerService;
    @Autowired
    private AdminService adminService;

    @PostMapping("/profile/{userId}")
    public String analystProfile(@PathVariable UUID userId, @RequestBody AnalystProfile analystProfile){
        return analystService.addProfile(analystProfile,userId);
    }

    @GetMapping("/profile/{userId}")
    public AnalystProfile getAnalystProfile(@PathVariable UUID userId){
        return analystService.getAnalystProfile(userId);
    }

    @PutMapping("/editProfile/{userId}")
    public ResponseEntity<Map<String, String>> editProfile(@PathVariable UUID userId, @RequestBody AnalystProfile analystProfile){
        analystService.updateProfile(analystProfile,userId);
        Map<String, String> map = new HashMap<>();
        map.put("message", "Profile updated successfully");
        return new ResponseEntity<>(map, HttpStatus.OK);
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

    @PostMapping("/save-report/{username}")
    public ResponseEntity<Map<String, String>> saveReport(@PathVariable String username,
                                                          @RequestBody ReportRequest request) {
        Users user = usersRepository.findByUsername(username);
        Report saved = analystService.saveReport(
                request.getName(),
                request.getResponseData(),
                user
        );
        Map<String, String> response = new HashMap<>();
        response.put("message", "Report saved successfully");
        response.put("reportName", saved.getName());
        response.put("username", user.getUsername());

        return ResponseEntity.ok(response);
    }


    @PostMapping("/update-report/{reportName}/username/{username}")
        public ResponseEntity<Report> updateReport(@PathVariable String reportName,@PathVariable String username,@RequestBody ReportRequest request) {
            Users user = usersRepository.findByUsername(username);
            String action = "updated";
            Report existingReport = analystService.getReportByName(reportName,user,action);
            existingReport.setName(request.getName());
            existingReport.setQueryConfig(request.getResponseData());
            reportRepository.save(existingReport);
            return ResponseEntity.ok(existingReport);
        }

        @GetMapping("/getReports")
        public ResponseEntity<List<ReportDetails>> getAllReports(){
            return ResponseEntity.ok(analystService.getAllReportDetails());
        }

        @GetMapping("/export/{reportName}/username/{username}")
        public ResponseEntity<byte[]> exportReport(@PathVariable String reportName,@PathVariable String username) throws IOException {
            return analystService.exportReportAsExcel(reportName,username);
        }

        @DeleteMapping("/report/{reportName}")
        public ResponseEntity<Map<String, String>> deleteReport(@PathVariable String reportName) {
            if (reportRepository.findByName(reportName).isPresent()) {
                reportRepository.delete(reportRepository.findByName(reportName).get());
                Map<String, String> map = new HashMap<>();
                map.put("message", "Report Deleted successfully");
                return new ResponseEntity<>(map, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

}
