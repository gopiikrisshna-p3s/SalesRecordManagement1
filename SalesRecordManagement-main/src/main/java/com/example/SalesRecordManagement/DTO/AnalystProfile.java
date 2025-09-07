package com.example.SalesRecordManagement.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
public class AnalystProfile {

    @NotBlank(message = "Analyst name is required")
    @Size(min = 2, max = 50, message = "Analyst name must be between 2 and 50 characters")
    private String analystName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String analystEmail;

    @NotBlank(message = "Phone number is required")
    private String phone; // no validation applied

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
}
