package ru.akartashov58.userwallet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.akartashov58.userwallet.entity.UserPhone;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPhoneRepository extends JpaRepository<UserPhone, Long> {

    boolean existsByPhone(String phone);

    Optional<UserPhone> findByPhoneAndUserId(String email, Long userId);

    List<UserPhone> findAllByUserId(Long userId);

    long countByUserId(Long userId);

}
