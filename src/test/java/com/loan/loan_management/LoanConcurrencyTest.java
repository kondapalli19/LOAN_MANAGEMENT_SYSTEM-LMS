//package com.loan.loan_management;
//
//import com.loan.loan_management.service.impl.LoanConcurrencyTestService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.ExecutionException;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.Future;
//
//@SpringBootTest
//class LoanConcurrencyTest {
//
//    @Autowired
//    private LoanConcurrencyTestService service;
//
//    @Test
//    void shouldDemonstrateDeadlock() throws Exception {
//
//        ExecutorService executor =
//                Executors.newFixedThreadPool(2);
//
//        CountDownLatch startLatch =
//                new CountDownLatch(1);
//
//        Future<?> transactionA = executor.submit(() -> {
//            await(startLatch);
//
//            service.lockLoans(48L, 49L);
//        });
//
//        Future<?> transactionB = executor.submit(() -> {
//            await(startLatch);
//
//            service.lockLoans(48L, 49L);
//        });
//
//        startLatch.countDown();
//
//        try {
//            transactionA.get();
//        } catch (ExecutionException e) {
//            System.out.println(
//                    "Transaction A failed: "
//                            + e.getCause()
//            );
//        }
//
//        try {
//            transactionB.get();
//        } catch (ExecutionException e) {
//            System.out.println(
//                    "Transaction B failed: "
//                            + e.getCause()
//            );
//        }
//
//        executor.shutdown();
//    }
//
//    private void await(CountDownLatch latch) {
//        try {
//            latch.await();
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//            throw new IllegalStateException(e);
//        }
//    }
//}