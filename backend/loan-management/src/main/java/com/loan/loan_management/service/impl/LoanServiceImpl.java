package com.loan.loan_management.service.impl;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.entity.LoanStatus;
import com.loan.loan_management.repository.LoanRepository;
import com.loan.loan_management.service.EmiCalculatorService;
import com.loan.loan_management.service.LoanService;
import com.loan.loan_management.specification.LoanSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final EmiCalculatorService emiCalculatorService;

    @Override
    public LoanEntity createLoan(LoanEntity loan) {

        loan.setInterestRate(new BigDecimal("8.5"));

        // 🔥 Calculate EMI before saving
        BigDecimal emi = emiCalculatorService.calculateEmi(
                loan.getLoanAmount(),
                loan.getInterestRate(),
                loan.getTenureMonths()
        );

        loan.setEmiAmount(emi);

        return loanRepository.save(loan);
    }

    @Override
    public LoanEntity getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    @Override
    public Page<LoanEntity> getLoansByUserId(Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        return loanRepository.findByUserId(userId, pageable);
    }

    @Override
    public Page<LoanEntity> searchLoans(
            Long userId,
            LoanStatus status,
            Boolean active,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        Specification<LoanEntity> spec =
                Specification.where(LoanSpecification.hasUserId(userId))
                        .and(LoanSpecification.hasStatus(status))
                        .and(LoanSpecification.isActive(active));

        return loanRepository.findAll(spec, pageable);
    }
}