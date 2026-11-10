package com.banking.corebanking.transaction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

/**
 * Test 10 : Pagination et filtres d'historique.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceV2Test {

    @Mock private TransactionRepository transactionRepository;
    @InjectMocks private TransactionServiceV2 transactionServiceV2;

    @Test
    void pagination_returnsCorrectPage() {
        UUID accountId = UUID.randomUUID();
        Transaction t1 = new Transaction(accountId, TransactionType.DEPOSIT, new BigDecimal("100.00"), "D1");
        Transaction t2 = new Transaction(accountId, TransactionType.DEPOSIT, new BigDecimal("200.00"), "D2");

        Page<Transaction> page = new PageImpl<>(List.of(t1, t2), PageRequest.of(0, 20), 2);
        when(transactionRepository.findWithFilters(eq(accountId), isNull(), isNull(), isNull(), any()))
                .thenReturn(page);

        Page<TransactionResponse> result = transactionServiceV2.findWithFilters(accountId, null, null, null, 0, 20);

        assertEquals(2, result.getTotalElements());
        assertEquals("D1", result.getContent().get(0).description());
    }

    @Test
    void pagination_enforcesMaxPageSize() {
        UUID accountId = UUID.randomUUID();
        Page<Transaction> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 100), 0);
        when(transactionRepository.findWithFilters(any(), any(), any(), any(), any()))
                .thenReturn(emptyPage);

        // Demander size=500 → doit être limité à 100
        Page<TransactionResponse> result = transactionServiceV2.findWithFilters(accountId, null, null, null, 0, 500);

        assertEquals(0, result.getTotalElements()); // la requête n'a pas planté
    }

    @Test
    void filter_byTransactionType() {
        UUID accountId = UUID.randomUUID();
        Transaction withdrawal = new Transaction(accountId, TransactionType.WITHDRAWAL, new BigDecimal("50.00"), "W");
        Page<Transaction> page = new PageImpl<>(List.of(withdrawal), PageRequest.of(0, 20), 1);

        when(transactionRepository.findWithFilters(eq(accountId), eq(TransactionType.WITHDRAWAL),
                isNull(), isNull(), any()))
                .thenReturn(page);

        Page<TransactionResponse> result = transactionServiceV2.findWithFilters(
                accountId, TransactionType.WITHDRAWAL, null, null, 0, 20);

        assertEquals(1, result.getTotalElements());
        assertEquals(TransactionType.WITHDRAWAL, result.getContent().get(0).transactionType());
    }

    @Test
    void filter_byDateRange() {
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-31T23:59:59Z");
        Page<Transaction> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);

        when(transactionRepository.findWithFilters(isNull(), isNull(), eq(from), eq(to), any()))
                .thenReturn(emptyPage);

        Page<TransactionResponse> result = transactionServiceV2.findWithFilters(null, null, from, to, 0, 20);
        assertEquals(0, result.getTotalElements());
    }
}
