package com.loan.loan_management.model.Loan;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class EligibilityResponse {

    private boolean eligible;
    private BigDecimal maxEligibleAmount;
    private BigDecimal estimatedEmi;
    private BigDecimal debtToIncomeRatio;
    private List<String> reasons; // why ineligible / notes
}