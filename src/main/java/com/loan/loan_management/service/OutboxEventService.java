package com.loan.loan_management.service;

import com.loan.loan_management.entity.OutboxEvent;
import com.loan.loan_management.entity.OutboxStatus;
import com.loan.loan_management.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OutboxEventService {

    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public void markAsPublished(final Long eventId) {

        OutboxEvent event = outboxEventRepository
                .findById(eventId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Outbox event not found: " + eventId
                        )
                );

        event.setStatus(OutboxStatus.PUBLISHED);
        event.setPublishedAt(LocalDateTime.now());
    }
}