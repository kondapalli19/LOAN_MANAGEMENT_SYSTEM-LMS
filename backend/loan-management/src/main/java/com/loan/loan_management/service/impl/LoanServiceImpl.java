package com.loan.loan_management.service.impl;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.repository.LoanRepository;
import com.loan.loan_management.service.EmiCalculatorService;
import com.loan.loan_management.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final EmiCalculatorService emiCalculatorService;

    @Override
    public LoanEntity createLoan(LoanEntity loan) {

        // 🔥 Calculate EMI before saving
        BigDecimal emi = emiCalculatorService.calculateEmi(
                loan.getLoanAmount(),
                loan.getInterestRate(),
                loan.getTenureMonths()
        );

        loan.setEmiAmount(emi);

        return loanRepository.save(loan);
    }
}