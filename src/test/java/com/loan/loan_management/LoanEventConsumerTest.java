//package com.loan.loan_management;
//
//import com.loan.loan_management.model.event.LoanApprovedEvent;
//import com.loan.loan_management.repository.ProcessedEventRepository;
//import com.loan.loan_management.service.LoanEventConsumer;
//import org.junit.jupiter.api.Test;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//import static org.mockito.Mockito.*;
//
//class LoanEventConsumerTest {
//
//    @Test
//    void shouldIgnoreDuplicateEvent() {
//
//        ProcessedEventRepository repository =
//                mock(ProcessedEventRepository.class);
//
//        LoanEventConsumer consumer =
//                new LoanEventConsumer(repository);
//
//        UUID eventId =
//                UUID.fromString(
//                        "294c8783-de2e-4d89-af78-03faa2c9fb55"
//                );
//
//        LoanApprovedEvent event = new LoanApprovedEvent(
//                eventId,
//                41L,
//                2L,
//                new BigDecimal("700.00"),
//                LocalDateTime.now()
//        );
//
//        // First delivery
//        when(repository.existsById(eventId))
//                .thenReturn(false);
//
//        consumer.consumeLoanApprovedEvent(event);
//
//        // Second delivery
//        when(repository.existsById(eventId))
//                .thenReturn(true);
//
//        consumer.consumeLoanApprovedEvent(event);
//
//        verify(repository, times(1))
//                .save(any());
//
//        verify(repository, times(2))
//                .existsById(eventId);
//    }
//}