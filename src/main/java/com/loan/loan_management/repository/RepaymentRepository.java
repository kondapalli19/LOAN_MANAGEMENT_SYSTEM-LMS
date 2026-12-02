package com.loan.loan_management.repository;

import com.loan.loan_management.entity.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface RepaymentRepository
        extends JpaRepository<Repayment, Long> {

    @Modifying
    @Query("""
    UPDATE Loan l
    SET l.outstandingAmount = l.outstandingAmount - :amount
    WHERE l.loanId = :loanId
      AND l.outstandingAmount >= :amount
""")
    int deductOutstandingAmount(
            @Param("loanId") Long loanId,
            @Param("amount") BigDecimal amount
    );
}