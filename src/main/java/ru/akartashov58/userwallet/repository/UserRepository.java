package ru.akartashov58.userwallet.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.akartashov58.userwallet.entity.User;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    @Query(value = """
            select u.id 
            from users u
                join email_data e on e.user_id = u.id
            where u.password = :password and e.email = :email
            """, nativeQuery = true)
    Optional<Long> findIdByPasswordAndPhone(@Param("password") String password,
                                            @Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :userId")
    Optional<User> findByIdWithLock(@Param("userId") Long userId);

    @Query("""
        SELECT u
        FROM User u
        WHERE (CAST(:birthday AS date) is null or u.birthday > CAST(:birthday AS date))
            and
                (CAST(:name as text) is null or LOWER(u.name) like LOWER(CONCAT('%', CAST(:name as text), '%')))
            and
                (:email is null or exists (
                    select 1
                    from UserEmail e
                    where e.userId = u.id AND e.email = :email
                ))
            and
                (:phone is null or exists (
                    SELECT 1
                    FROM UserPhone p
                    WHERE p.userId = u.id
                      AND p.phone = :phone
                ))
        """)
    Page<User> findUsers(
            @Param("birthday") LocalDate birthday,
            @Param("name") String name,
            @Param("email") String email,
            @Param("phone") String phone,
            Pageable pageable
    );
}
