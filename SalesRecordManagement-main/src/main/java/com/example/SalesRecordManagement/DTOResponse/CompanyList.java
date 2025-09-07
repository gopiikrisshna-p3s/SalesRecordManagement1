package com.example.SalesRecordManagement.DTOResponse;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CompanyList {
    private List<String> companyName;
}
