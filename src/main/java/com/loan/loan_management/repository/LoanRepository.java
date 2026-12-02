package com.loan.loan_management.repository;

import com.loan.loan_management.entity.Loan;
import com.loan.loan_management.entity.LoanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {

    Page<Loan> findByUserId(Long userId, Pageable pageable);

    boolean existsByUserIdAndStatus(Long userId, LoanStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Loan l WHERE l.loanId = :loanId")
    Optional<Loan> findByIdForUpdate(@Param("loanId") Long loanId);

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