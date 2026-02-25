package com.loan.loan_management.controller;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.entity.LoanStatus;
import com.loan.loan_management.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public LoanEntity createLoan(@RequestBody LoanEntity loan) {
        return loanService.createLoan(loan);
    }

    @GetMapping("/{loanId}")
    public LoanEntity getLoanById(@PathVariable Long loanId) {
        return loanService.getLoanById(loanId);
    }

    @GetMapping("/user/{userId}")
    public Page<LoanEntity> getLoansByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return loanService.getLoansByUserId(userId, page, size);
    }

    @GetMapping("/search")
    public Page<LoanEntity> searchLoans(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return loanService.searchLoans(userId, status, active, page, size);
    }

}