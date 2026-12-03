package ru.akartashov58.userwallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.akartashov58.userwallet.entity.UserEmail;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserEmailRepository extends JpaRepository<UserEmail, Long> {

    boolean existsByEmail(String email);

    Optional<UserEmail> findByEmailAndUserId(String email, Long userId);

    List<UserEmail> findAllByUserId(Long userId);

    long countByUserId(Long userId);

}
