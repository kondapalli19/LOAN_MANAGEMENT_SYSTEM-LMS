package com.loan.loan_management.model.Loan;

import com.loan.loan_management.util.DocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Set;

@Validated
@ConfigurationProperties(prefix = "loan")
public record LoanProperties(
        @NotNull @DecimalMin("0.01") BigDecimal interestRate,
        @Valid @NotNull Eligibility eligibility,
        @Valid @NotNull Documents documents
) {

    public record Eligibility(
            @DefaultValue("650") @Min(300) @Max(900) int minCreditScore,
            @DefaultValue("0.50") @DecimalMin("0.01") @DecimalMax("1.00") BigDecimal maxDti
    ) {}

    public record Documents(
            @NotEmpty Set<String> allowedContentTypes,
            @DefaultValue({"ID_PROOF", "INCOME_PROOF"}) Set<DocumentType> requiredForApproval
    ) {}
}
