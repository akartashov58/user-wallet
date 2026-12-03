package ru.akartashov58.userwallet.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.akartashov58.userwallet.service.wallet.AccountService;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceScheduler {

    private final AccountService accountService;

    @Scheduled(initialDelay = 30_000, fixedRate = 30_000)
    public void run() {
        log.info("User balance up started");
        accountService.increaseBalanceByPercent();
        log.info("User balance up finished");
    }
}
