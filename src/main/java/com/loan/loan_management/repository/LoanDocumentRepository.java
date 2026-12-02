package com.loan.loan_management.repository;

import com.loan.loan_management.entity.LoanDocument;
import com.loan.loan_management.util.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanDocumentRepository extends JpaRepository<LoanDocument, Long> {
    List<LoanDocument> findByLoanId(Long loanId);
    boolean existsByLoanIdAndDocumentType(Long loanId, DocumentType documentType);
}