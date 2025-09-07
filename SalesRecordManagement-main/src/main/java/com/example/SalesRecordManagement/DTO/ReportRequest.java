package com.example.SalesRecordManagement.DTO;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportRequest {
    @NotBlank(message = "Name is required")
    private String name;
    @NotBlank(message = "Response is required")
    private JsonNode responseData;
}