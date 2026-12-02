package com.loan.loan_management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repayment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long repaymentId;

    @NotNull
    @Column(name = "loan_id", nullable = false)
    private Long loanId;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "repayment_date", nullable = false)
    private LocalDateTime repaymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RepaymentStatus status;
}