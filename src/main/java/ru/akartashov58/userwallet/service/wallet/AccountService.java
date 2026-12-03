package ru.akartashov58.userwallet.service.wallet;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.akartashov58.userwallet.entity.Account;
import ru.akartashov58.userwallet.exception.ResourceNotFoundException;
import ru.akartashov58.userwallet.exception.TransferStateException;
import ru.akartashov58.userwallet.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public void increaseBalanceByPercent() {
        try {
            accountRepository.increaseBalanceByPercent();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void transfer(Long userIdFrom, Long userIdTo, BigDecimal value) {
        log.info("Transfer from {} to {} with value {}", userIdFrom, userIdTo, value);
        if (userIdFrom.equals(userIdTo)) {
            throw new TransferStateException("User " + userIdFrom + " can't be transferred to " + userIdTo);
        }
        if (Objects.isNull(value) || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransferStateException("Transfer value must be positive");
        }

        Map<Long, Account> accountMap = accountRepository.findAllByListIdWithLock(List.of(userIdFrom, userIdTo))
                .stream()
                .collect(Collectors.toMap(
                        account -> account.getUser().getId(),
                        Function.identity()
                ));
        Account fromAccount = accountMap.get(userIdFrom);
        Account toAccount = accountMap.get(userIdTo);

        if (fromAccount == null) {
            log.warn("Account from {} not found", userIdFrom);
            throw new ResourceNotFoundException("Account for user " + userIdFrom + " not found");
        }
        if (toAccount == null) {
            log.warn("Account to {} not found", userIdTo);
            throw new ResourceNotFoundException("Account for user " + userIdTo + " not found");
        }

        if (fromAccount.getBalance().compareTo(value) < 0) {
            throw new TransferStateException("There are not enough funds");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(value));
        toAccount.setBalance(toAccount.getBalance().add(value));
        accountRepository.saveAll(List.of(fromAccount, toAccount));
    }
}
