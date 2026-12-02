package com.loan.loan_management.model.Loan;

import com.loan.loan_management.entity.LoanStatus;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class LoanUpdateRequest {

    private BigDecimal loanAmount;
    private BigDecimal interestRate;
    private Integer tenureMonths;
    private LoanStatus status;
    private Boolean active;

    private Long version;
}
