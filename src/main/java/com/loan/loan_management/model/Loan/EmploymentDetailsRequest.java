package com.loan.loan_management.model.Loan;

import com.loan.loan_management.util.EmploymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmploymentDetailsRequest {

    @NotNull
    private EmploymentType employmentType; // SALARIED, SELF_EMPLOYED, BUSINESS

    @NotBlank
    private String employerName;

    @NotBlank
    private String designation;

    @NotNull @DecimalMin("0.00")
    private BigDecimal monthlyIncome;

    @NotNull @Min(0)
    private Integer yearsOfExperience;

    @NotNull @PastOrPresent
    private LocalDate employedSince;

    private String employerAddress;
}
