package ru.akartashov58.userwallet.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.akartashov58.userwallet.entity.Account;
import ru.akartashov58.userwallet.entity.User;
import ru.akartashov58.userwallet.entity.UserEmail;
import ru.akartashov58.userwallet.entity.UserPhone;
import ru.akartashov58.userwallet.repository.AccountRepository;
import ru.akartashov58.userwallet.repository.UserEmailRepository;
import ru.akartashov58.userwallet.repository.UserPhoneRepository;
import ru.akartashov58.userwallet.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DebugListener {

    private final UserRepository userRepository;
    private final UserPhoneRepository userPhoneRepository;
    private final UserEmailRepository userEmailRepository;
    private final AccountRepository accountRepository;

//    @EventListener
//    public void onApplicationEvent(ApplicationReadyEvent event) {
//        User user1 = User.builder()
//                .birthday(LocalDate.of(2026, 6, 3))
//                .password("password")
//                .name("Ivan Ivanov")
//                .build();
//        userRepository.save(user1);
//
//        Account account1 = Account.builder().balance(BigDecimal.valueOf(100)).startBalance(BigDecimal.valueOf(100)).user(user1).build();
//        accountRepository.save(account1);
//
//        UserEmail user1Email1 = UserEmail.builder().email("test@example.com").userId(user1.getId()).build();
//        UserEmail user1Email2 = UserEmail.builder().email("ivan123@curva.com").userId(user1.getId()).build();
//        userEmailRepository.saveAll(Set.of(user1Email1, user1Email2));
//
//        UserPhone user1Phone = UserPhone.builder().phone("79008765432").userId(user1.getId()).build();
//        userPhoneRepository.save(user1Phone);
//
//        User user2 = User.builder()
//                .birthday(LocalDate.of(2026, 10, 8))
//                .password("1234")
//                .name("Ivan Pupkinov")
//                .build();
//        userRepository.save(user2);
//
//        Account account2 = Account.builder().balance(BigDecimal.valueOf(210)).startBalance(BigDecimal.valueOf(210)).user(user2).build();
//        accountRepository.save(account2);
//
//        UserEmail user2Email1 = UserEmail.builder().email("vasya@schprehen.com").userId(user2.getId()).build();
//        UserEmail user2Email2 = UserEmail.builder().email("vasya99@schprehen.com").userId(user2.getId()).build();
//        userEmailRepository.saveAll(Set.of(user2Email1, user2Email2));
//
//        UserPhone user2Phone = UserPhone.builder().phone("79001234567").userId(user2.getId()).build();
//        userPhoneRepository.save(user2Phone);
//    }
}
