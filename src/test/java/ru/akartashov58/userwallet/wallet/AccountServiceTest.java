package ru.akartashov58.userwallet.wallet;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.akartashov58.userwallet.entity.Account;
import ru.akartashov58.userwallet.entity.User;
import ru.akartashov58.userwallet.exception.ResourceNotFoundException;
import ru.akartashov58.userwallet.exception.TransferStateException;
import ru.akartashov58.userwallet.repository.AccountRepository;
import ru.akartashov58.userwallet.service.wallet.AccountService;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(AccountServiceTest.Config.class)
public class AccountServiceTest {

    public static final long USER_ID_FROM = 1L;
    public static final long USER_ID_TO = 2L;

    @Configuration
    @Import({AccountService.class})
    static class Config { }

    @Autowired
    AccountService accountService;
    @MockitoBean
    AccountRepository accountRepository;

    @Test
    void transfer_throwIfUserIdFromEqualsUserIdToTest() {
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_FROM, BigDecimal.valueOf(100L)))
                .isInstanceOf(TransferStateException.class);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_throwIfUserIdFromAccountNotFoundTest() {
        when(accountRepository.findAllByListIdWithLock(List.of(USER_ID_FROM, USER_ID_TO))).thenReturn(stubExistAccount2());
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(100L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void transfer_throwIfUserIdToAccountNotFoundTest() {
        when(accountRepository.findAllByListIdWithLock(List.of(USER_ID_FROM, USER_ID_TO))).thenReturn(stubExistAccount1());
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(100L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void transfer_throwIfBalanceLessValueTest() {
        when(accountRepository.findAllByListIdWithLock(List.of(USER_ID_FROM, USER_ID_TO))).thenReturn(stubExistAccounts());
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(101L)))
                .isInstanceOf(TransferStateException.class);
        verify(accountRepository, never()).saveAll(any());
    }

    @Test
    void transfer_throwIfValueIsZeroTest() {
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.ZERO)).isInstanceOf(TransferStateException.class);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_throwIfValueIsNegativeTest() {
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(-50))).isInstanceOf(TransferStateException.class);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_throwIfValueIsNullTest() {
        assertThatThrownBy(() -> accountService.transfer(USER_ID_FROM, USER_ID_TO, null)).isInstanceOf(TransferStateException.class);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_successTest() {
        when(accountRepository.findAllByListIdWithLock(List.of(USER_ID_FROM, USER_ID_TO))).thenReturn(stubExistAccounts());
        accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(50L));

        ArgumentCaptor<List<Account>> captor = ArgumentCaptor.forClass(List.class);
        verify(accountRepository, times(1)).saveAll(captor.capture());
        List<Account> savedAccounts = captor.getValue();
        assertEquals(2, savedAccounts.size());

        Account savedFrom = savedAccounts.stream()
                .filter(account -> account.getUser().getId().equals(USER_ID_FROM))
                .findFirst()
                .orElseThrow();
        assertEquals(0, savedFrom.getBalance().compareTo(BigDecimal.valueOf(50)));

        Account savedTo = savedAccounts.stream()
                .filter(account -> account.getUser().getId().equals(USER_ID_TO))
                .findFirst()
                .orElseThrow();
        assertEquals(0, savedTo.getBalance().compareTo(BigDecimal.valueOf(250)));
    }

    @Test
    void transfer_successWhenBalanceEqualsValueTest() {
        when(accountRepository.findAllByListIdWithLock(List.of(USER_ID_FROM, USER_ID_TO))).thenReturn(stubExistAccounts());

        accountService.transfer(USER_ID_FROM, USER_ID_TO, BigDecimal.valueOf(100));

        ArgumentCaptor<List<Account>> captor = ArgumentCaptor.forClass(List.class);
        verify(accountRepository, times(1)).saveAll(captor.capture());
        List<Account> savedAccounts = captor.getValue();
        assertEquals(2, savedAccounts.size());

        Account savedFrom = savedAccounts.stream()
                .filter(account -> account.getUser().getId().equals(USER_ID_FROM))
                .findFirst()
                .orElseThrow();
        assertEquals(0, savedFrom.getBalance().compareTo(BigDecimal.ZERO));

        Account savedTo = savedAccounts.stream()
                .filter(account -> account.getUser().getId().equals(USER_ID_TO))
                .findFirst()
                .orElseThrow();
        assertEquals(0, savedTo.getBalance().compareTo(BigDecimal.valueOf(300)));
    }


    private static List<Account> stubExistAccount1() {
        return List.of(stubAccountUser1());
    }
    private static List<Account> stubExistAccount2() {
        return List.of(stubAccountUser2());
    }
    private static List<Account> stubExistAccounts() {
        return List.of(stubAccountUser1(), stubAccountUser2());
    }

    private static Account stubAccountUser1() {
        return Account.builder()
                .balance(BigDecimal.valueOf(100L))
                .startBalance(BigDecimal.valueOf(100L))
                .user(User.builder()
                        .id(USER_ID_FROM)
                        .build())
                .build();
    }
    private static Account stubAccountUser2() {
        return Account.builder()
                .balance(BigDecimal.valueOf(200L))
                .startBalance(BigDecimal.valueOf(200L))
                .user(User.builder()
                        .id(USER_ID_TO)
                        .build())
                .build();
    }
}
