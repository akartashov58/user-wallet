package ru.akartashov58.userwallet.service.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.akartashov58.userwallet.entity.UserEmail;
import ru.akartashov58.userwallet.exception.EmailExistException;
import ru.akartashov58.userwallet.exception.LastEmailException;
import ru.akartashov58.userwallet.exception.ResourceNotFoundException;
import ru.akartashov58.userwallet.repository.UserEmailRepository;
import ru.akartashov58.userwallet.util.EmailUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserEmailService {

    private final UserEmailRepository userEmailRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "userEmails", key = "#userId")
    public List<String> findEmailsByUserId(Long userId) {
        return userEmailRepository.findAllByUserId(userId)
                .stream()
                .map(UserEmail::getEmail)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "userEmails", key = "#userId")
    public UserEmail create(Long userId, String email) {
        email = EmailUtils.normalizeEmail(email);
        log.info("Creating email for user {} with normalized email {}", userId, email);
        if (userEmailRepository.existsByEmail(email)) {
            throw new EmailExistException("Email " + email + " already exists");
        }
        return userEmailRepository.save(UserEmail.builder()
                .userId(userId)
                .email(email)
                .build()
        );
    }

    @Transactional
    @CacheEvict(value = "userEmails", key = "#userId")
    public UserEmail update(Long userId, String from, String to) {
        String oldEmail = EmailUtils.normalizeEmail(from);
        String newEmail = EmailUtils.normalizeEmail(to);
        log.info("Updating email for user {} with normalized email from {} to {}", userId, oldEmail, newEmail);
        UserEmail existUserEmail = userEmailRepository.findByEmailAndUserId(oldEmail, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Email %s for userId=%s not found".formatted(oldEmail, userId))
                );
        if (userEmailRepository.existsByEmail(newEmail)) {
            throw new EmailExistException("Email " + newEmail + " already exists");
        }
        existUserEmail.setEmail(newEmail);
        return userEmailRepository.save(existUserEmail);
    }

    @Transactional
    @CacheEvict(value = "userEmails", key = "#userId")
    public void delete(Long userId, String email) {
        String deletedEmail = EmailUtils.normalizeEmail(email);
        log.info("Deleting email for user {} with normalized email {}", userId, deletedEmail);
        UserEmail deletedUserEmail = userEmailRepository.findByEmailAndUserId(deletedEmail, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Email %s for userId=%s not found".formatted(deletedEmail, userId)));
        if (userEmailRepository.countByUserId(userId) == 1) {
            throw new LastEmailException("User " + userId + " must have at least 1 email");
        }
        userEmailRepository.delete(deletedUserEmail);
    }

}
