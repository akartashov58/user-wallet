package ru.akartashov58.userwallet.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.akartashov58.userwallet.entity.Account;

import java.util.List;

@Repository
public interface AccountRepository extends CrudRepository<Account, Long> {

    @Modifying
    @Query(value = """
            update account a
            set balance = stg.newBalance
            from (
                select * from (select user_id,
                                      balance,
                                      balance * 1.1 as newBalance,
                                      start_balance * 2.07    as maxBalance
                               from account)
                where newBalance < maxBalance) stg
            where a.user_id = stg.user_id
            """, nativeQuery = true)
    void increaseBalanceByPercent();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.user.id in :userIdList")
    List<Account> findAllByListIdWithLock(@Param("userIdList") List<Long> userIdList);
}
