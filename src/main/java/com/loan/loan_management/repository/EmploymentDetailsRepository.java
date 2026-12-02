package com.loan.loan_management.repository;

import com.loan.loan_management.entity.EmploymentDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmploymentDetailsRepository extends JpaRepository<EmploymentDetails, Long> {
    boolean existsByLoanId(Long loanId);
    Optional<EmploymentDetails> findByLoanId(Long loanId);
}
