package com.example.SalesRecordManagement.Service;

import com.example.SalesRecordManagement.DTO.AdminProfileDto;
import com.example.SalesRecordManagement.DTO.RegisterRequest;
import com.example.SalesRecordManagement.DTOResponse.*;
import com.example.SalesRecordManagement.Entity.*;
import com.example.SalesRecordManagement.Repository.*;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private AuditLogsRepository auditLogsRepository;
    @Autowired
    private AdminProfileRepository adminProfileRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CustomerService customerService;

    public Boolean deleteLog(String logName){
        AuditLogs auditLogs = auditLogsRepository.findByAction(logName);
        auditLogsRepository.delete(auditLogs);
        return true;
    }

    public AdminProfileDto getAdminProfile(UUID id){
        Users user = usersRepository.findById(id).orElseThrow();
        AdminProfile adminProfile = adminProfileRepository.findByUser(user);
        return AdminProfileDto.builder()
                .name(adminProfile.getName())
                .email(adminProfile.getEmail())
                .phone(adminProfile.getPhone())
                .dateOfBirth(adminProfile.getDateOfBirth())
                .address(adminProfile.getAddress())
                .build();
    }

    public String addProfile(UUID id, AdminProfileDto adminProfileDto){
        Users users = usersRepository.findById(id).get();
        AdminProfile  adminProfile = AdminProfile.builder()
                .name(adminProfileDto.getName())
                .email(adminProfileDto.getEmail())
                .phone(adminProfileDto.getPhone())
                .Address(adminProfileDto.getAddress())
                .dateOfBirth(adminProfileDto.getDateOfBirth())
                .user(users)
                .build();
        adminProfileRepository.save(adminProfile);
        return "Admin Profile added Successfully";
    }

    public String editProfile(UUID id, AdminProfileDto adminProfileDto){
        Users users = usersRepository.findById(id).get();
        AdminProfile adminProfile = adminProfileRepository.findByUser(users);
        adminProfile.setName(adminProfileDto.getName());
        adminProfile.setEmail(adminProfileDto.getEmail());
        adminProfile.setPhone(adminProfileDto.getPhone());
        adminProfile.setAddress(adminProfileDto.getAddress());
        adminProfile.setDateOfBirth(adminProfileDto.getDateOfBirth());
        adminProfileRepository.save(adminProfile);
        return "Admin Profile Edited Successfully";
    }

    public String createUser(RegisterRequest registerRequest){
        Users users = Users.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role(registerRequest.getRole())
                .build();
        usersRepository.save(users);

        return "User Created!";
    }

    public List<UserListResponse> getAllUsers(){
       return usersRepository.findAll()
                    .stream().map(user -> UserListResponse.builder()
                       .username(user.getUsername())
                       .role(user.getRole())
                       .build())
               .collect(Collectors.toList());
    }

    public Boolean deactivateUser(String username) {
        Users user = usersRepository.findByUsername(username);
        user.setActive(false);
        usersRepository.save(user);
        return  true;
    }

    public List<AuditLogsResponse> getLogDetails(){
        return auditLogsRepository.findAll()
                .stream().map(log -> AuditLogsResponse.builder()
                        .LogId(log.getLogId())
                        .action(log.getAction())
                        .timestamp(log.getTimestamp())
                        .username(log.getUser().getUsername())
                        .build())
                .collect(Collectors.toList());
    }

    public List<AuditLogsResponse> getLogDetailsbyDate(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogsRepository.findLogsByDateRange(startDate, endDate);
    }

    public CompanyList getCompanyList(){
        List<Company> companies = companyRepository.findAll();
        List<String> companyNames = companies.stream()
                .map(Company::getCompanyName)
                .toList();
        return CompanyList.builder()
                .companyName(companyNames)
                .build();
    }

    public ProductList getProductList(){
        List<Product> products = productRepository.findAll();
        List<String> productNames = products.stream()
                .map(Product::getProductName)
                .toList();
        return ProductList.builder()
                .productList(productNames)
                .build();
    }

    public CustomerProfileList getCustomerProfileList() {
        List<CustomerProfileResponse> customerProfiles = customerRepository.findAll()
                .stream()
                .map(customerService::getCustomerProfile) // reuse your existing function
                .toList();

        return CustomerProfileList.builder()
                .customerProfileList(customerProfiles) // assuming CustomerProfileList has a field like `List<CustomerProfileResponse> profiles`
                .build();
    }


}
