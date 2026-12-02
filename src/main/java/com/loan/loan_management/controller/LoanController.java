package com.loan.loan_management.controller;

import com.loan.loan_management.entity.*;
import com.loan.loan_management.model.ApiResponse;
import com.loan.loan_management.model.Loan.*;
import com.loan.loan_management.model.search.SearchAndSortRequest;
import com.loan.loan_management.service.LoanService;
import com.loan.loan_management.util.DocumentType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/loans")
@Slf4j
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/eligibility")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER', 'USER')")
    public ResponseEntity<ApiResponse<EligibilityResponse>> checkEligibility(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @Valid @RequestBody final EligibilityRequest request) {
        log.info("Received eligibility check for user: {}", request.getUserId());
        return ResponseEntity.ok(loanService.checkEligibility(request));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Loan>> createLoan(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @RequestHeader("Idempotency-Key") final String idempotencyKey,
            @Valid @RequestBody final LoanRequest request) {
        log.info("Received request to create Loan with id: {}", request);
        ApiResponse<Loan> response = loanService.createLoan(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{loanId}/employment")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<EmploymentDetails>> addEmploymentDetails(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId,
            @Valid @RequestBody final EmploymentDetailsRequest request) {
        log.info("Adding employment details for loan: {}", loanId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.addEmploymentDetails(loanId, request));
    }

    @PostMapping(value = "/{loanId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<LoanDocument>> addDocument(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId,
            @RequestParam("documentType") final DocumentType documentType,
            @RequestParam("file") final MultipartFile file) {
        log.info("Uploading {} for loan: {}", documentType, loanId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.addDocument(loanId, documentType, file));
    }

    @GetMapping("/{loanId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER') or @loanSecurity.isOwner(#loanId)")
    public ResponseEntity<ApiResponse<Loan>> getLoanById(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId) {
        log.info("Received request to retrieve loan details with ID: {}", loanId);
        ApiResponse<Loan> response = loanService.getLoanById(loanId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@loanSecurity.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<Page<Loan>>> getAllLoanByUserId(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long userId,
            @Valid final SearchAndSortRequest request) {
        log.info("Received request to retrieve loan details with user Id {}", userId);
        ApiResponse<Page<Loan>> response = loanService.getAllLoanByUserId(userId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{loanId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Loan>> updateLoan(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId,
            @Valid @RequestBody final LoanUpdateRequest loan) {
        return ResponseEntity.ok(loanService.updateLoan(loanId, loan));
    }

    @DeleteMapping("/{loanId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Void>> deleteLoan(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId,
            @RequestParam final Long version) {
        ApiResponse<Void> response = loanService.deleteLoan(loanId, version);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{loanId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Loan>> approveLoan(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId) {
        log.info("Received request to approve Loan with id: {}", loanId);
        ApiResponse<Loan> response = loanService.approveLoan(loanId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{loanId}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Loan>> rejectLoan(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId) {
        log.info("Received request to reject Loan with id: {}", loanId);
        ApiResponse<Loan> response = loanService.rejectLoan(loanId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{loanId}/repayments")
    @PreAuthorize("hasAnyRole('ADMIN', 'LOAN_OFFICER')")
    public ResponseEntity<ApiResponse<Repayment>> createRepayment(
            @RequestHeader("x-fapi-auth-date") final String authDate,
            @RequestHeader("x-fapi-customer-ip-address") final String customerIpAddress,
            @RequestHeader("x-fapi-interaction-id") final String interactionId,
            @PathVariable final Long loanId,
            @Valid @RequestBody final RepaymentRequest request) {
        ApiResponse<Repayment> response = loanService.createRepayment(loanId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public Page<Loan> searchLoans(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return loanService.searchLoans(userId, status, active, page, size);
    }

//    @PostMapping("/test-kafka-failure")
//    public ResponseEntity<Void> testKafkaFailure() {
//
//        loanEventProducer.publishTestFailureEvent();
//
//        return ResponseEntity.ok().build();
//    }
}