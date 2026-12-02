package com.loan.loan_management.service.impl;

import com.loan.loan_management.entity.*;
import com.loan.loan_management.exception.ConflictException;
import com.loan.loan_management.exception.NotFoundException;
import com.loan.loan_management.model.ApiResponse;
import com.loan.loan_management.model.Loan.*;
import com.loan.loan_management.model.event.LoanApprovedEvent;
import com.loan.loan_management.model.search.SearchAndSortRequest;
import com.loan.loan_management.repository.*;
import com.loan.loan_management.service.EmiCalculatorService;
import com.loan.loan_management.service.FileStorageService;
import com.loan.loan_management.service.LoanService;
import com.loan.loan_management.specification.LoanSpecification;
import com.loan.loan_management.util.DocumentType;
import com.loan.loan_management.util.IdempotencyHashUtil;
import jakarta.ws.rs.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.loan.loan_management.util.StatusCode.SUCCESS;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final EmiCalculatorService emiCalculatorService;
    private final IdempotencyRequestRepository idempotencyRequestRepository;
    private final RepaymentRepository repaymentRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final EmploymentDetailsRepository employmentRepository;
    private final LoanDocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final LoanProperties loanProperties;

    @Override
    @Transactional(
            propagation = Propagation.REQUIRED,
            isolation = Isolation.READ_COMMITTED
    )
    public ApiResponse<Loan> createLoan(
            final LoanRequest request,
            final String idempotencyKey) {

        String requestHash = IdempotencyHashUtil.generateHash(request);

        Optional<IdempotencyRequest> existingRequest =
                idempotencyRequestRepository.findByIdempotencyKey(idempotencyKey);

        if (existingRequest.isPresent()) {

            IdempotencyRequest idempotencyRequest = existingRequest.get();

            if (!idempotencyRequest.getRequestHash().equals(requestHash)) {
                throw new ConflictException(
                        "Idempotency-Key has already been used for a different request"
                );
            }

            if (idempotencyRequest.getStatus() == IdempotencyStatus.COMPLETED) {

                Loan existingLoan = loanRepository.findById(
                        idempotencyRequest.getLoanId()
                ).orElseThrow(() ->
                        new NotFoundException(
                                "Loan associated with idempotency key not found"
                        )
                );

                return ApiResponse.<Loan>builder()
                        .status(SUCCESS)
                        .message("Loan already created")
                        .data(existingLoan)
                        .build();
            }

            throw new ConflictException(
                    "A request with this Idempotency-Key is currently being processed"
            );
        }

        IdempotencyRequest idempotencyRequest =
                IdempotencyRequest.builder()
                        .idempotencyKey(idempotencyKey)
                        .requestHash(requestHash)
                        .status(IdempotencyStatus.PROCESSING)
                        .createdAt(LocalDateTime.now())
                        .build();

        try {
            idempotencyRequestRepository.saveAndFlush(idempotencyRequest);
        } catch (DataIntegrityViolationException ex) {

            IdempotencyRequest existingIdempotencyRequest =
                    idempotencyRequestRepository
                            .findByIdempotencyKey(idempotencyKey)
                            .orElseThrow(() -> ex);

            if (!existingIdempotencyRequest.getRequestHash().equals(requestHash)) {
                throw new ConflictException(
                        "Idempotency-Key has already been used for a different request"
                );
            }

            throw new ConflictException(
                    "A request with this Idempotency-Key is currently being processed"
            );
        }

        return createLoanInternal(request, idempotencyRequest);
    }

    private ApiResponse<Loan> createLoanInternal(
            final LoanRequest request,
            final IdempotencyRequest idempotencyRequest) {

        BigDecimal interestRate = loanProperties.interestRate();

        BigDecimal emi = emiCalculatorService.calculateEmi(
                request.getLoanAmount(),
                interestRate,
                request.getTenureMonths()
        );

        Loan loan = Loan.builder()
                .userId(request.getUserId())
                .loanAmount(request.getLoanAmount())
                .interestRate(interestRate)
                .tenureMonths(request.getTenureMonths())
                .emiAmount(emi)
                .status(LoanStatus.PENDING)
                .createdDate(LocalDate.now())
                .active(true)
                .outstandingAmount(request.getLoanAmount())
                .build();

        Loan savedLoan = loanRepository.save(loan);

        idempotencyRequest.setLoanId(savedLoan.getLoanId());
        idempotencyRequest.setStatus(IdempotencyStatus.COMPLETED);

        return ApiResponse.<Loan>builder()
                .status(SUCCESS)
                .message("Loan created successfully")
                .data(savedLoan)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<EligibilityResponse> checkEligibility(final EligibilityRequest req) {
        List<String> reasons = new ArrayList<>();

        BigDecimal emi = emiCalculatorService.calculateEmi(
                req.getRequestedAmount(), loanProperties.interestRate(), req.getTenureMonths());

        BigDecimal obligations = Objects.requireNonNullElse(
                req.getExistingMonthlyObligations(), BigDecimal.ZERO);

        BigDecimal dti = obligations.add(emi)
                .divide(req.getMonthlyIncome(), 4, RoundingMode.HALF_UP);

        int minScore = loanProperties.eligibility().minCreditScore();
        BigDecimal maxDti = loanProperties.eligibility().maxDti();

        if (req.getCreditScore() != null && req.getCreditScore() < minScore) {
            reasons.add("Credit score below minimum of " + minScore);
        }
        if (dti.compareTo(maxDti) > 0) {
            reasons.add("Debt-to-income ratio exceeds "
                    + maxDti.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%");
        }
        if (loanRepository.existsByUserIdAndStatus(req.getUserId(), LoanStatus.DEFAULTED)) {
            reasons.add("Existing defaulted loan");
        }

        EligibilityResponse response = EligibilityResponse.builder()
                .eligible(reasons.isEmpty())
                .estimatedEmi(emi)
                .debtToIncomeRatio(dti)
                .reasons(reasons)
                .build();

        return ApiResponse.<EligibilityResponse>builder()
                .status(SUCCESS)
                .message(reasons.isEmpty() ? "Eligible for loan" : "Not eligible for loan")
                .data(response)
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<EmploymentDetails> addEmploymentDetails(
            final Long loanId, final EmploymentDetailsRequest req) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found with id: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ConflictException("Employment details can only be added to a PENDING loan");
        }
        if (employmentRepository.existsByLoanId(loanId)) {
            throw new ConflictException("Employment details already exist for this loan");
        }

        EmploymentDetails details = EmploymentDetails.builder()
                .loanId(loanId)
                .employmentType(req.getEmploymentType())
                .employerName(req.getEmployerName())
                .designation(req.getDesignation())
                .monthlyIncome(req.getMonthlyIncome())
                .yearsOfExperience(req.getYearsOfExperience())
                .employedSince(req.getEmployedSince())
                .employerAddress(req.getEmployerAddress())
                .createdAt(LocalDateTime.now())
                .build();

        return ApiResponse.<EmploymentDetails>builder()
                .status(SUCCESS)
                .message("Employment details added successfully")
                .data(employmentRepository.save(details))
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<LoanDocument> addDocument(
            final Long loanId, final DocumentType type, final MultipartFile file) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found with id: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ConflictException("Documents can only be added to a PENDING loan");
        }
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        if (!loanProperties.documents().allowedContentTypes().contains(file.getContentType())) {
            throw new BadRequestException("Only " + loanProperties.documents().allowedContentTypes()
                    + " files are allowed");
        }
        if (documentRepository.existsByLoanIdAndDocumentType(loanId, type)) {
            throw new ConflictException(type + " has already been uploaded for this loan");
        }

        String storagePath = fileStorageService.store(loanId, file);

        LoanDocument doc = LoanDocument.builder()
                .loanId(loanId)
                .documentType(type)
                .fileName(StringUtils.cleanPath(
                        Objects.requireNonNullElse(file.getOriginalFilename(), "unnamed")))
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .storagePath(storagePath)
                .uploadedAt(LocalDateTime.now())
                .build();

        return ApiResponse.<LoanDocument>builder()
                .status(SUCCESS)
                .message("Document uploaded successfully")
                .data(documentRepository.save(doc))
                .build();
    }

//    @Transactional(
//            propagation = Propagation.REQUIRED,
//            isolation = Isolation.READ_COMMITTED
//    )    this is the default as it is same as @Transactional

//    @TransactionalEventListener(
//            phase = TransactionPhase.AFTER_COMMIT
//    )
//    public void handleLoanCreated(LoanCreatedEvent event) {
//
//        notificationService.notifyManager(event.loanId());
//        notificationService.notifyBank(event.loanId());
//    }

    @Override
    @Cacheable(value = "loans", key = "#loanId")
    @Transactional(readOnly = true)
    public ApiResponse<Loan> getLoanById(final Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found"));

        log.info("Retrieved loan details from database: {}", loan);

        return ApiResponse.<Loan>builder()
                .status(SUCCESS)
                .message("Loan retrieved successfully")
                .data(loan)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Page<Loan>> getAllLoanByUserId(final Long userId, final SearchAndSortRequest request) {

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(request.getSortBy()).ascending()
        );

        Page<Loan> loans = loanRepository.findByUserId(userId, pageable);

        return ApiResponse.<Page<Loan>>builder()
                .status(SUCCESS)
                .message("Loans fetched successfully")
                .data(loans)
                .build();
    }

    @Override
    @Transactional
    @CacheEvict(value = "loans", key = "#loanId")
    public ApiResponse<Loan> updateLoan(final Long loanId, final LoanUpdateRequest updatedLoan) {
        Loan existingLoan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found with id: " + loanId));

        if (!existingLoan.getVersion().equals(updatedLoan.getVersion())) {
            throw new ConflictException(
                    "Loan was modified by another user. Please refresh and try again."
            );
        }

        if (updatedLoan.getLoanAmount() != null) {
            existingLoan.setLoanAmount(updatedLoan.getLoanAmount());
        }
        if (updatedLoan.getInterestRate() != null) {
            existingLoan.setInterestRate(updatedLoan.getInterestRate());
        }
        if (updatedLoan.getTenureMonths() != null) {
            existingLoan.setTenureMonths(updatedLoan.getTenureMonths());
        }
        if (updatedLoan.getStatus() != null) {
            existingLoan.setStatus(updatedLoan.getStatus());
        }
        if (updatedLoan.getActive() != null) {
            existingLoan.setActive(updatedLoan.getActive());
        }

        Loan response = loanRepository.save(existingLoan);

        return ApiResponse.<Loan>builder()
                .status(SUCCESS)
                .message("Loan updated successfully")
                .data(response)
                .build();
    }

    @Transactional
    @CacheEvict(value = "loans", key = "#loanId")
    public ApiResponse<Void> deleteLoan(final Long loanId, final Long version) {
        log.info("Deleting loan with ID: {}", loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found with id: " + loanId));

        if (!loan.getVersion().equals(version)) {
            throw new ConflictException(
                    "Loan was modified by another user. Please refresh and try again."
            );
        }

        loanRepository.delete(loan);
        log.info("Loan deleted with load Id: '{}'", loanId);

        return ApiResponse.<Void>builder()
                .status(SUCCESS)
                .message("Loan deleted successfully")
                .build();
    }

    @Override
    @Transactional
    @CacheEvict(value = "loans", key = "#loanId")
    public ApiResponse<Loan> approveLoan(final Long loanId) {
        Loan loan = loanRepository.findByIdForUpdate(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found"));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new ConflictException("Loan cannot be approved because it is already approved");
        }

        if (!employmentRepository.existsByLoanId(loanId)) {
            throw new ConflictException("Employment details are required before approval");
        }

        for (DocumentType required : loanProperties.documents().requiredForApproval()) {
            if (!documentRepository.existsByLoanIdAndDocumentType(loanId, required)) {
                throw new ConflictException(required + " is required before approval");
            }
        }

        loan.setStatus(LoanStatus.APPROVED);

        LoanApprovedEvent event = new LoanApprovedEvent(
                UUID.randomUUID(),
                loan.getLoanId(),
                loan.getUserId(),
                loan.getLoanAmount(),
                LocalDateTime.now()
        );

        try {

            // 3. Convert event to JSON
            String payload = objectMapper.writeValueAsString(event);

            // 4. Store event in outbox
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .eventId(event.eventId())
                    .eventType("LoanApprovedEvent")
                    .aggregateType("Loan")
                    .aggregateId(loan.getLoanId())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            outboxEventRepository.save(outboxEvent);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to create loan approval outbox event",
                    e
            );
        }

        return ApiResponse.<Loan>builder()
                .status(SUCCESS)
                .message("Loan Approved Successfully.")
                .data(loan)
                .build();
    }

    @Override
    @Transactional
    @CacheEvict(value = "loans", key = "#loanId")
    public ApiResponse<Loan> rejectLoan(final Long loanId) {
        Loan loan = loanRepository.findByIdForUpdate(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found"));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Only pending loans can be rejected");
        }

        loan.setStatus(LoanStatus.REJECTED);

        return ApiResponse.<Loan>builder()
                .status(SUCCESS)
                .message("Loan Rejected Successfully.")
                .data(loan)
                .build();
    }

    @Override
    @CacheEvict(value = "loans", key = "#loanId")
    @Transactional
    public ApiResponse<Repayment> createRepayment(
            final Long loanId,
            final RepaymentRequest request) {

        int updatedRows = loanRepository.deductOutstandingAmount(
                loanId,
                request.getAmount()
        );

        if (updatedRows == 0) {
            throw new ConflictException(
                    "Repayment amount exceeds the outstanding loan amount "
                            + "or loan does not exist"
            );
        }

        Repayment repayment = Repayment.builder()
                .loanId(loanId)
                .amount(request.getAmount())
                .repaymentDate(LocalDateTime.now())
                .status(RepaymentStatus.SUCCESS)
                .build();

        Repayment savedRepayment =
                repaymentRepository.save(repayment);

        return ApiResponse.<Repayment>builder()
                .status(SUCCESS)
                .message("Repayment processed successfully")
                .data(savedRepayment)
                .build();
    }

    @Transactional
    public void lockLoansInOrder(final Long firstLoanId, final Long secondLoanId) {

        loanRepository.findByIdForUpdate(firstLoanId)
                .orElseThrow(() ->
                        new NotFoundException("First loan not found"));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Thread interrupted", e);
        }

        loanRepository.findByIdForUpdate(secondLoanId)
                .orElseThrow(() ->
                        new NotFoundException("Second loan not found"));
    }

    @Override
    public Page<Loan> searchLoans(
            Long userId,
            LoanStatus status,
            Boolean active,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        Specification<Loan> spec =
                Specification.where(LoanSpecification.hasUserId(userId))
                        .and(LoanSpecification.hasStatus(status))
                        .and(LoanSpecification.isActive(active));

        return loanRepository.findAll(spec, pageable);
    }
}