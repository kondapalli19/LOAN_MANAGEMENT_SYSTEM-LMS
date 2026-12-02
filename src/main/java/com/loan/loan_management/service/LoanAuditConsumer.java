package com.loan.loan_management.service;

import com.loan.loan_management.model.event.LoanApprovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanAuditConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "loan-events",
            groupId = "loan-audit-consumer"
    )
    public void consumeLoanApprovedEvent(
            final String payload) {

        try {

            LoanApprovedEvent event =
                    objectMapper.readValue(
                            payload,
                            LoanApprovedEvent.class
                    );

            log.info(
                    "AUDIT: Loan approved - eventId={}, loanId={}, userId={}, amount={}",
                    event.eventId(),
                    event.loanId(),
                    event.userId(),
                    event.loanAmount()
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to process loan audit event",
                    e
            );
        }
    }
}