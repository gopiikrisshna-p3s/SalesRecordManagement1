package com.example.SalesRecordManagement.Service;

import com.example.SalesRecordManagement.DTO.CustomerProfile;
import com.example.SalesRecordManagement.DTOResponse.*;
import com.example.SalesRecordManagement.Entity.*;
import com.example.SalesRecordManagement.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class CustomerService {
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private CustomerRepository customerRepository;

    public String updateProfile(CustomerProfile customerProfile, UUID id) {
        Users users = usersRepository.findById(id).get();
        Customer customer = customerRepository.findByUser(users).orElseThrow();
            customer.setCustomerName(customerProfile.getCustomerName());
            customer.setEmail(customerProfile.getEmail());
            customer.setAddress(customerProfile.getAddress());
            customer.setPhone(customerProfile.getPhone());
            customer.setDateOfBirth(customerProfile.getBirthDate());
            customerRepository.save(customer);
        return "Customer Profile Updated Successfully";
    }

    public CustomerProfileResponse getCustomerProfile(Customer customer) {
        List<CompanyResponse> companies = companyRepository.findAllByCustomer(customer)
                .stream()
                .map(company -> {
                    List<ProductResponse> products = productRepository.findByCompany(company)
                            .stream()
                            .flatMap(product -> {
                                Sale sale = saleRepository.findByProduct(product);
                                return Stream.of(ProductResponse.builder()
                                        .productId(product.getProductId())
                                        .productName(product.getProductName())
                                        .category(product.getCategory())
                                        // from Sale entity
                                        .date(sale.getDate())
                                        .quantity(sale.getQuantity())
                                        .price(sale.getPrice())
                                        .revenue(sale.getRevenue())
                                        .cost(sale.getCost())
                                        .profit(sale.getProfit())
                                        .region(sale.getRegion())
                                        .build());
                            })
                            .toList();

                    return new CompanyResponse(
                            company.getCompanyId(),
                            company.getCompanyName(),
                            company.getCompanyAddress(),
                            products
                    );
                })
                .toList();

        return CustomerProfileResponse.builder()
                .customerId(customer.getCustomerId())
                .customerName(customer.getCustomerName())
                .email(customer.getEmail())
                .address(customer.getAddress())
                .phone(customer.getPhone())
                .birthDate(customer.getDateOfBirth())
                .companyList(companies)
                .build();
    }



    public List<ProductSalesResponse> getTopProductsByCompany(String companyName) {
        Company company = companyRepository.findByCompanyName(companyName);
        List<Object[]> results = saleRepository.findTopProductsByCompany(company.getCompanyId());

        return results.stream()
                .map(prod -> new ProductSalesResponse(
                        ((Product) prod[0]).getProductId(),
                        ((Product) prod[0]).getProductName(),
                        ((Product) prod[0]).getCategory(),
                        (Long) prod[1]
                ))
                .toList();
    }

    public List<ProductSalesReportResponse> getSalesReportByProduct(String productName) {
        Product product = productRepository.findByProductName(productName);
        List<Object[]> results = saleRepository.getSalesReportByProduct(product.getProductId());

        return results.stream().map(obj -> ProductSalesReportResponse.builder()
                .productId((UUID) obj[0])
                .productName((String) obj[1])
                .category((String) obj[2])
                .date((LocalDate) obj[3])
                .quantity(((Number) obj[4]).intValue())
                .price(((Number) obj[5]).doubleValue())
                .revenue(((Number) obj[6]).doubleValue())
                .cost(((Number) obj[7]).doubleValue())
                .profit(((Number) obj[8]).doubleValue())
                .region((String) obj[9])
                .build()
        ).toList();
    }
    public List<ProductSalesReportResponse> getRecentSalesByProduct(UUID productId, int limit) {
        List<Object[]> results = saleRepository.getRecentSalesByProduct(productId);

        return results.stream()
                .limit(limit)
                .map(obj -> ProductSalesReportResponse.builder()
                        .productId((UUID) obj[0])
                        .productName((String) obj[1])
                        .category((String) obj[2])
                        .date((LocalDate) obj[3])
                        .quantity((Integer) obj[4])
                        .price((Double) obj[5])
                        .revenue((Double) obj[6])
                        .cost((Double) obj[7])
                        .profit((Double) obj[8])
                        .region((String) obj[9])
                        .build()
                )
                .toList();
    }

    public List<RecentSaleResponse> getRecentSalesByUser(UUID userId) {
        List<RecentSaleResponse> allSales = saleRepository.findRecentSalesByUser(userId);
        return allSales.stream().limit(3).toList();
    }
}
