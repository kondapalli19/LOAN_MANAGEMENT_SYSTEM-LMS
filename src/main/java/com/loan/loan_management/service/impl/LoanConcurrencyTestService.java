package com.loan.loan_management.service.impl;

import com.loan.loan_management.exception.NotFoundException;
import com.loan.loan_management.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanConcurrencyTestService {

    private final LoanRepository loanRepository;

    @Transactional
    public void lockLoans(
            final Long firstLoanId,
            final Long secondLoanId) {

        loanRepository.findByIdForUpdate(firstLoanId)
                .orElseThrow(() ->
                        new NotFoundException("First loan not found"));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        loanRepository.findByIdForUpdate(secondLoanId)
                .orElseThrow(() ->
                        new NotFoundException("Second loan not found"));
    }
}
