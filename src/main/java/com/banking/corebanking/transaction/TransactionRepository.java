package com.banking.corebanking.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(UUID accountId);

    @Query("""
            SELECT t FROM Transaction t
            WHERE (:accountId IS NULL OR t.accountId = :accountId)
              AND (:transactionType IS NULL OR t.transactionType = :transactionType)
              AND (:from IS NULL OR t.createdAt >= :from)
              AND (:to IS NULL OR t.createdAt <= :to)
            ORDER BY t.createdAt DESC
            """)
    Page<Transaction> findWithFilters(
            @Param("accountId") UUID accountId,
            @Param("transactionType") TransactionType transactionType,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );
}
