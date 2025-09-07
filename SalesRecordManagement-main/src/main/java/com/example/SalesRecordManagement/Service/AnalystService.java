package com.example.SalesRecordManagement.Service;

import com.example.SalesRecordManagement.DTO.AnalystProfile;
import com.example.SalesRecordManagement.DTO.ViewerProfile;
import com.example.SalesRecordManagement.DTOResponse.ProductSalesReportResponse;
import com.example.SalesRecordManagement.DTOResponse.ReportDetails;
import com.example.SalesRecordManagement.Entity.*;
import com.example.SalesRecordManagement.Repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AnalystService {
    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private ReportRepository reportRepository;
    @Autowired
    private AnalystRepository analystRepository;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private AuditLogsRepository auditLogsRepository;

    public String addProfile(AnalystProfile analystProfile, UUID id){
        Users users = usersRepository.findById(id).orElseThrow(()-> new RuntimeException("User not found!"));
        Analyst analyst = Analyst.builder()
                .user(users)
                .name(analystProfile.getAnalystName())
                .email(analystProfile.getAnalystEmail())
                .Address(analystProfile.getAddress())
                .dateOfBirth(analystProfile.getDateOfBirth())
                .phone(analystProfile.getPhone())
                .build();
        analystRepository.save(analyst);
        return "Analyst Profile Saved Successfully!";
    }

    public String updateProfile(AnalystProfile analystProfile, UUID id){
        Users users = usersRepository.findById(id).orElseThrow(()-> new RuntimeException("User not found!"));
        Analyst analyst = analystRepository.findByUser(users);
        analyst.setName(analystProfile.getAnalystName());
        analyst.setEmail(analystProfile.getAnalystEmail());
        analyst.setAddress(analystProfile.getAddress());
        analyst.setDateOfBirth(analystProfile.getDateOfBirth());
        analyst.setPhone(analystProfile.getPhone());
        analystRepository.save(analyst);
        return "Analyst Profile Saved Successfully!";
    }

    public AnalystProfile getAnalystProfile(UUID userId){
        Users user = usersRepository.findById(userId).orElseThrow(()-> new RuntimeException("User not found!"));
        Analyst analyst = analystRepository.findByUser(user);
        return AnalystProfile.builder()
                .analystName(analyst.getName())
                .analystEmail(analyst.getEmail())
                .phone(analyst.getPhone())
                .address(analyst.getAddress())
                .dateOfBirth(analyst.getDateOfBirth())
                .build();
    }

    public List<ProductSalesReportResponse> getSalesReportByRegion(String region) {
        return saleRepository.findSalesByRegion(region);
    }

    public Report saveReport(String name, JsonNode responseData, Users user) {
        Report report = Report.builder()
                .name(name)
                .queryConfig(responseData)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();

        AuditLogs audit = AuditLogs.builder()
                .user(user)
                .action("Uploaded Report for " + name)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogsRepository.save(audit);

        return reportRepository.save(report);
    }

    public Report getReportByName(String name,Users user,String action) {
        Report report = reportRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Report not found with name: " + name));

        AuditLogs audit = AuditLogs.builder()
                .user(user)
                .action(action+" Report of " + name)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogsRepository.save(audit);

        return report;
    }

    public List<ReportDetails> getAllReportDetails(){
        return reportRepository.findAll()
                .stream().map(report -> ReportDetails.builder()
                        .ReportName(report.getName())
                        .reportDate(report.getCreatedAt())
                        .build())
                .toList();
    }

    public ResponseEntity<byte[]> exportReportAsExcel(String reportName,String username) throws IOException {
        Users user = usersRepository.findByUsername(username);
        String action = "exported (Excel)";
        Report report = getReportByName(reportName,user,action);

        JsonNode jsonData = report.getQueryConfig();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Report Data");

            int rowIndex = 0;

            if (jsonData.isArray() && jsonData.size() > 0) {

                JsonNode firstObj = jsonData.get(0);
                Row headerRow = sheet.createRow(rowIndex++);
                int colIndex = 0;
                for (Iterator<String> it = firstObj.fieldNames(); it.hasNext(); ) {
                    String field = it.next();
                    headerRow.createCell(colIndex++).setCellValue(field);
                }

                for (JsonNode obj : jsonData) {
                    Row row = sheet.createRow(rowIndex++);
                    colIndex = 0;
                    for (Iterator<String> it = firstObj.fieldNames(); it.hasNext(); ) {
                        String field = it.next();
                        String value = obj.has(field) ? obj.get(field).asText() : "";
                        row.createCell(colIndex++).setCellValue(value);
                    }
                }
            } else {

                Row headerRow = sheet.createRow(rowIndex++);
                Row valueRow = sheet.createRow(rowIndex++);
                int colIndex = 0;
                for (Iterator<String> it = jsonData.fieldNames(); it.hasNext(); ) {
                    String field = it.next();
                    headerRow.createCell(colIndex).setCellValue(field);
                    valueRow.createCell(colIndex).setCellValue(jsonData.get(field).asText());
                    colIndex++;
                }
            }
            workbook.write(out);
        }

        byte[] content = out.toByteArray();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", reportName + ".xlsx");

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }


}
