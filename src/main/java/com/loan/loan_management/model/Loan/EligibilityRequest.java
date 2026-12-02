package com.loan.loan_management.model.Loan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EligibilityRequest {
    @NotNull
    private Long userId;

    @NotNull @DecimalMin("1000.00")
    private BigDecimal requestedAmount;

    @NotNull @Min(3) @Max(360)
    private Integer tenureMonths;

    @NotNull @DecimalMin("0.00")
    private BigDecimal monthlyIncome;

    @DecimalMin("0.00")
    private BigDecimal existingMonthlyObligations = BigDecimal.ZERO;

    @Min(300) @Max(900)
    private Integer creditScore;
}