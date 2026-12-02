package com.loan.loan_management.service;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoanBackgroundJob {

    @Value("${app.instance-id}")
    private String instanceId;

    @Scheduled(fixedRate = 30_000)
    @SchedulerLock(
            name = "loanBackgroundJob",
            lockAtMostFor = "25s",
            lockAtLeastFor = "10s"
    )
    public void processLoanBackgroundTasks() {

        log.info(
                "Background loan job started on instance {}",
                instanceId
        );

        // Background processing will go here.

        log.info(
                "Background loan job completed on instance {}",
                instanceId
        );
    }
}