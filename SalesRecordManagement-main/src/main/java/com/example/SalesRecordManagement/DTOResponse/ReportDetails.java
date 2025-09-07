package com.example.SalesRecordManagement.DTOResponse;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReportDetails {
    private String ReportName;
    private LocalDateTime reportDate;

}
