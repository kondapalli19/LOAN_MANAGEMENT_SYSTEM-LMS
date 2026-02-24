package com.loan.loan_management.controller;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public LoanEntity createLoan(@RequestBody LoanEntity loan) {
        return loanService.createLoan(loan);
    }
}