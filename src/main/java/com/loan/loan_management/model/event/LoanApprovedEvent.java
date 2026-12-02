package com.loan.loan_management.model.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record LoanApprovedEvent(
        UUID eventId,
        Long loanId,
        Long userId,
        BigDecimal loanAmount,
        LocalDateTime occurredAt
) {
}