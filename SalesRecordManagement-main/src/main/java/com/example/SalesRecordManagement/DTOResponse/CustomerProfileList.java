package com.example.SalesRecordManagement.DTOResponse;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CustomerProfileList {
    List<CustomerProfileResponse> customerProfileList;
}


