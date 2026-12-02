package com.loan.loan_management.service;

import com.loan.loan_management.entity.OutboxEvent;
import com.loan.loan_management.entity.OutboxStatus;
import com.loan.loan_management.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private static final String LOAN_EVENTS_TOPIC = "loan-events";

    private final OutboxEventRepository outboxEventRepository;
    private final OutboxEventService outboxEventService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedRate = 5000)
    public void publishPendingEvents() {

        var events = outboxEventRepository
                .findTop100ByStatusOrderByCreatedAtAsc(
                        OutboxStatus.PENDING
                );

        if (events.isEmpty()) {
            return;
        }

        log.info(
                "Found {} pending outbox events",
                events.size()
        );

        for (OutboxEvent event : events) {
            publishEvent(event);
        }
    }

    private void publishEvent(final OutboxEvent event) {

        kafkaTemplate.send(
                LOAN_EVENTS_TOPIC,
                event.getAggregateId().toString(),
                event.getPayload()
        ).whenComplete((result, exception) -> {

            if (exception != null) {

                log.error(
                        "Failed to publish outbox event: eventId={}, aggregateId={}",
                        event.getEventId(),
                        event.getAggregateId(),
                        exception
                );

                return;
            }

            outboxEventService.markAsPublished(event.getId());

            log.info(
                    "Outbox event published: eventId={}, aggregateId={}, partition={}, offset={}",
                    event.getEventId(),
                    event.getAggregateId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );
        });
    }
}