package ru.akartashov58.userwallet.service.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.akartashov58.userwallet.entity.User;
import ru.akartashov58.userwallet.entity.UserEmail;
import ru.akartashov58.userwallet.entity.UserPhone;
import ru.akartashov58.userwallet.exception.ResourceNotFoundException;
import ru.akartashov58.userwallet.repository.UserRepository;
import ru.akartashov58.userwallet.service.user.dto.UserFilterRequest;
import ru.akartashov58.userwallet.service.user.dto.UserFilterResponse;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User findByIdWithLock(Long userId) {
        return userRepository.findByIdWithLock(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));
    }

    @Transactional(readOnly = true)
    public Optional<Long> findUserIdByPasswordAndEmail(String email, String password) {
        return userRepository.findIdByPasswordAndPhone(password, email);
    }

    @Transactional(readOnly = true)
    public Page<UserFilterResponse> findUsersByFilter(UserFilterRequest filter) {
        Pageable pageable = PageRequest.of(
                filter.page(),
                filter.size(),
                Sort.by("id").ascending()
        );
        return userRepository.findUsers(filter.birthday(), filter.name(), filter.email(), filter.phone(), pageable)
                .map(user -> new UserFilterResponse(
                        user.getId(),
                        user.getName(),
                        user.getBirthday(),
                        user.getEmails().stream()
                                .map(UserEmail::getEmail)
                                .collect(Collectors.toSet()),
                        user.getPhones().stream()
                                .map(UserPhone::getPhone)
                                .collect(Collectors.toSet())
                ));
    }

}
