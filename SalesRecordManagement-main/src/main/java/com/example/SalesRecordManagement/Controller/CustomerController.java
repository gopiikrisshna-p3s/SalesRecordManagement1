package com.example.SalesRecordManagement.Controller;
import com.example.SalesRecordManagement.DTO.CustomerProfile;
import com.example.SalesRecordManagement.DTOResponse.CustomerProfileResponse;
import com.example.SalesRecordManagement.DTOResponse.ProductSalesReportResponse;
import com.example.SalesRecordManagement.DTOResponse.ProductSalesResponse;
import com.example.SalesRecordManagement.DTOResponse.RecentSaleResponse;
import com.example.SalesRecordManagement.Entity.Customer;
import com.example.SalesRecordManagement.Entity.Users;
import com.example.SalesRecordManagement.Repository.CustomerRepository;
import com.example.SalesRecordManagement.Repository.UsersRepository;
import com.example.SalesRecordManagement.Service.CustomerService;
import com.example.SalesRecordManagement.Service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private FileUploadService fileUploadService;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CustomerService customerService;


    @PutMapping("/profile/{userId}")
    public ResponseEntity<Map<String, String>> editProfile(@PathVariable UUID userId, @RequestBody CustomerProfile customerProfile){
        customerService.updateProfile(customerProfile,userId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Customer Profile Updated Successfully");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload/{id}")
    public ResponseEntity<Map<String, String>> uploadFile(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) throws IOException {

        Users users = usersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        fileUploadService.processFileUpload(file, users);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Data saved successfully!");

        return ResponseEntity.ok(response);  // Return a JSON response
    }


    @GetMapping("/profile/{id}")
    public CustomerProfileResponse profile(@PathVariable UUID id){
        Users users = usersRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        Customer customer = customerRepository.findByUser(users).orElseThrow();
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
    @GetMapping("/products/{productId}/recent-sales")
    public ResponseEntity<List<ProductSalesReportResponse>> getRecentSales(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "3") int limit) {

        return ResponseEntity.ok(customerService.getRecentSalesByProduct(productId, limit));
    }

    @GetMapping("/{userId}/recent-sales")
    public List<RecentSaleResponse> getRecentSales(@PathVariable UUID userId) {
        return customerService.getRecentSalesByUser(userId);
    }
}