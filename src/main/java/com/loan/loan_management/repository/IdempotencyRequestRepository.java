package com.loan.loan_management.repository;


import com.loan.loan_management.model.Loan.IdempotencyRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyRequestRepository
        extends JpaRepository<IdempotencyRequest, Long> {

    Optional<IdempotencyRequest> findByIdempotencyKey(String idempotencyKey);
}