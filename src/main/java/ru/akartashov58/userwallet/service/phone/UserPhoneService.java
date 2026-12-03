package ru.akartashov58.userwallet.service.phone;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.akartashov58.userwallet.entity.UserPhone;
import ru.akartashov58.userwallet.exception.LastPhoneException;
import ru.akartashov58.userwallet.exception.PhoneExistException;
import ru.akartashov58.userwallet.exception.ResourceNotFoundException;
import ru.akartashov58.userwallet.repository.UserPhoneRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserPhoneService {

    private final UserPhoneRepository userPhoneRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "userPhones", key = "#userId")
    public List<String> findPhonesByUserId(Long userId) {
        return userPhoneRepository.findAllByUserId(userId)
                .stream()
                .map(UserPhone::getPhone)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "userPhones", key = "#userId")
    public UserPhone create(Long userId, String phone) {
        log.info("Creating phone for user {}, phone= {}", userId, phone);
        if (userPhoneRepository.existsByPhone(phone)) {
            throw new PhoneExistException("Phone " + phone + " already exists");
        }
        return userPhoneRepository.save(UserPhone.builder()
                .userId(userId)
                .phone(phone)
                .build()
        );
    }

    @Transactional
    @CacheEvict(value = "userPhones", key = "#userId")
    public UserPhone update(Long userId, String oldPhone, String newPhone) {
        log.info("Updating oldPhone {} to new {} for user {}", oldPhone, newPhone, userId);
        UserPhone existUserPhone = userPhoneRepository.findByPhoneAndUserId(oldPhone, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Phone %s for userId=%s not found".formatted(oldPhone, userId))
                );
        if (userPhoneRepository.existsByPhone(newPhone)) {
            throw new PhoneExistException("Phone " + newPhone + " already exists");
        }
        existUserPhone.setPhone(newPhone);
        return userPhoneRepository.save(existUserPhone);
    }

    @Transactional
    @CacheEvict(value = "userPhones", key = "#userId")
    public void delete(Long userId, String phone) {
        log.info("Deleting phone {} for user {}", phone, userId);
        UserPhone deletedUserPhone = userPhoneRepository.findByPhoneAndUserId(phone, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Phone %s for userId=%s not found".formatted(phone, userId)));
        if (userPhoneRepository.countByUserId(userId) == 1) {
            throw new LastPhoneException("User " + userId + " must have at least 1 phone");
        }
        userPhoneRepository.delete(deletedUserPhone);
    }

}
