package com.loan.loan_management.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.loan.loan_management.util.DocumentType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "loan_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_id", nullable = false)
    private Long loanId;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    private String fileName;
    private String contentType;
    private Long fileSize;
    @JsonIgnore
    private String storagePath; // internal path, don't expose it in API responses
    private LocalDateTime uploadedAt;
}