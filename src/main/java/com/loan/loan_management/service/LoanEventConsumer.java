package com.loan.loan_management.service;

import com.loan.loan_management.entity.ProcessedEvent;
import com.loan.loan_management.model.event.LoanApprovedEvent;
import com.loan.loan_management.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanEventConsumer {

    private static final String CONSUMER_NAME =
            "loan-management-consumer";

    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "3",
            dltTopicSuffix = ".DLT",
            kafkaTemplate = "defaultRetryTopicKafkaTemplate"
    )
    @KafkaListener(
            topics = "loan-events",
            groupId = "loan-management-consumer"
    )
    public void consumeLoanApprovedEvent(
            final String payload) {

        try {
            LoanApprovedEvent event =
                    objectMapper.readValue(
                            payload,
                            LoanApprovedEvent.class
                    );

            if (processedEventRepository.existsById(event.eventId())) {

                log.info(
                        "Duplicate event ignored: eventId={}, loanId={}",
                        event.eventId(),
                        event.loanId()
                );

                return;
            }

            log.info(
                    "Processing LoanApprovedEvent: eventId={}, loanId={}",
                    event.eventId(),
                    event.loanId()
            );

            processedEventRepository.save(
                    ProcessedEvent.builder()
                            .eventId(event.eventId())
                            .consumerName(CONSUMER_NAME)
                            .processedAt(LocalDateTime.now())
                            .build()
            );

            log.info(
                    "LoanApprovedEvent processed successfully: eventId={}, loanId={}",
                    event.eventId(),
                    event.loanId()
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to process LoanApprovedEvent",
                    e
            );
        }
    }

    @DltHandler
    public void handleDlt(final String payload) {

        log.error(
                "DLT EVENT: payload={}",
                payload
        );
    }
}