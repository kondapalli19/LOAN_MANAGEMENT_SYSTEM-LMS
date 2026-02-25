package com.loan.loan_management.service;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.entity.LoanStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface LoanService {

    LoanEntity createLoan(LoanEntity loan);

    LoanEntity getLoanById(Long loanId);

    Page<LoanEntity> getLoansByUserId(Long userId, int page, int size);

    Page<LoanEntity> searchLoans(
            Long userId,
            LoanStatus status,
            Boolean active,
            int page,
            int size);
}
