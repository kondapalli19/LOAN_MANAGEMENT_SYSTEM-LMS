package com.loan.loan_management.service;

import com.loan.loan_management.entity.*;
import com.loan.loan_management.model.ApiResponse;
import com.loan.loan_management.model.Loan.*;
import com.loan.loan_management.model.search.SearchAndSortRequest;
import com.loan.loan_management.util.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface LoanService {

    ApiResponse<Loan> createLoan(final LoanRequest request, String idempotencyKey);

    ApiResponse<EligibilityResponse> checkEligibility(EligibilityRequest request);

    ApiResponse<EmploymentDetails> addEmploymentDetails(Long loanId, EmploymentDetailsRequest request);

    ApiResponse<LoanDocument> addDocument(Long loanId, DocumentType type, MultipartFile file);

    ApiResponse<Loan> getLoanById(final Long loanId);

    ApiResponse<Page<Loan>> getAllLoanByUserId(final Long userId, final SearchAndSortRequest request);

    ApiResponse<Loan> updateLoan(final Long loanId, final LoanUpdateRequest updatedLoan);

    ApiResponse<Void> deleteLoan(final Long loanId, final Long version);

    ApiResponse<Loan> rejectLoan(final Long loanId);

    ApiResponse<Loan> approveLoan(final Long loanId);

    ApiResponse<Repayment> createRepayment(Long loanId, RepaymentRequest request);

    Page<Loan> searchLoans(
            Long userId,
            LoanStatus status,
            Boolean active,
            int page,
            int size);
}
