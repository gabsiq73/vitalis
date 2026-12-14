package com.vitalis.demo.repository;

import com.vitalis.demo.model.AccountPayable;
import com.vitalis.demo.model.enums.AccountPayableCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountPayableRepository extends JpaRepository<AccountPayable, UUID> {
    Page<AccountPayable> findByCategory(AccountPayableCategory category, Pageable pageable);

    @Query("""
            select coalesce(sum(account.amount), 0)
            from AccountPayable account
            where account.category = :category and account.paidDate is null
            """)
    BigDecimal sumOpenAmount(AccountPayableCategory category);

    List<AccountPayable> findByCategoryAndPaidDateBetween(AccountPayableCategory category, LocalDate start, LocalDate end);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountPayable> findOneById(UUID id);
}
