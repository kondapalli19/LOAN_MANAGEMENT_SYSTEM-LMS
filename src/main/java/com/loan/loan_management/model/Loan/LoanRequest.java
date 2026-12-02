package com.loan.loan_management.model.Loan;

import com.loan.loan_management.entity.LoanStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class LoanRequest {

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "loan_amount", nullable = false)
    private BigDecimal loanAmount;

    @NotNull
    @Min(1)
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

}
