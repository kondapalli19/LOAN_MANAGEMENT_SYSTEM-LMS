package com.loan.loan_management.entity;

import com.loan.loan_management.util.EmploymentType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employment_details")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmploymentDetails {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loan_id", nullable = false, unique = true)
    private Long loanId;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;
    private String employerName;
    private String designation;
    private BigDecimal monthlyIncome;
    private Integer yearsOfExperience;
    private LocalDate employedSince;
    private String employerAddress;
    private LocalDateTime createdAt;
}