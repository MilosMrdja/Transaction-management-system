package com.tmsserver.service;

import com.tmsserver.adapter.exception.BadRequestError;
import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;
import com.tmsserver.application.mapper.TransactionMapper;
import com.tmsserver.application.service.impl.TransactionServiceImpl;
import com.tmsserver.domain.model.Transaction;
import com.tmsserver.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private TransactionMapper mapper;

    @InjectMocks
    private TransactionServiceImpl service;

    private CreateTransactionRequest request;
    private Transaction transaction;
    private TransactionResponse response;

    @BeforeEach
    void setUp() {

        request = new CreateTransactionRequest(
                LocalDate.now(),
                "1122-3344",
                "John Doe",
                new BigDecimal("100.00")
        );

        transaction = new Transaction(
                null,
                request.getTransactionDate(),
                request.getAccountNumber(),
                request.getAccountHolderName(),
                request.getAmount(),
                null
        );

        response = new TransactionResponse(
                1L,
                request.getTransactionDate(),
                request.getAccountNumber(),
                request.getAccountHolderName(),
                request.getAmount(),
                "Pending"
        );
    }

    @Test
    void createTransaction_ShouldReturnResponse_WhenSuccessful() {

        when(mapper.toDomain(any(CreateTransactionRequest.class))).thenReturn(transaction);
        when(repository.save(any(Transaction.class))).thenReturn(transaction);
        when(mapper.toResponse(any(Transaction.class))).thenReturn(response);

        // WHEN - Pozivamo metodu koju zapravo testiramo
        TransactionResponse result = service.createTransaction(request);

        // THEN - Proveravamo da li su rezultati ispravni (Asercije)
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Pending", result.getStatus());
        assertEquals(new BigDecimal("100.00"), result.getAmount());

        // Provera da li je repozitorijum stvarno pozvan tačno jednom
        verify(repository, Mockito.times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_ShouldThrow_WhenDateIsInFuture() {

        request.setTransactionDate(LocalDate.now().plusDays(1));

        BadRequestError ex = assertThrows(
                BadRequestError.class,
                () -> service.createTransaction(request)
        );

        assertEquals(
                "Transaction date cannot be in the future.",
                ex.getMessage()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void createTransaction_ShouldThrow_WhenDateIsOlderThanTwoYears() {

        request.setTransactionDate(LocalDate.now().minusYears(3));

        BadRequestError ex = assertThrows(
                BadRequestError.class,
                () -> service.createTransaction(request)
        );

        assertEquals(
                "Transaction date is too far in the past. Maximum allowed is 2 years ago.",
                ex.getMessage()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void createTransaction_ShouldPropagateRepositoryException() {

        when(mapper.toDomain(request)).thenReturn(transaction);

        when(repository.save(any(Transaction.class)))
                .thenThrow(new RuntimeException("CSV write failed"));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.createTransaction(request)
        );

        assertEquals("CSV write failed", ex.getMessage());

        verify(repository).save(any());
    }

    @Test
    void getAllTransactions_ShouldReturnMappedTransactions() {

        List<Transaction> transactions = List.of(transaction);

        when(repository.findAll()).thenReturn(transactions);

        when(mapper.toResponseList(transactions))
                .thenReturn(List.of(response));

        List<TransactionResponse> result = service.getAllTransactions();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.getFirst().getAccountHolderName());

        verify(repository).findAll();
        verify(mapper).toResponseList(transactions);
    }

    @Test
    void getAllTransactions_ShouldReturnEmptyList() {

        when(repository.findAll()).thenReturn(List.of());

        when(mapper.toResponseList(List.of()))
                .thenReturn(List.of());

        List<TransactionResponse> result = service.getAllTransactions();

        assertTrue(result.isEmpty());

        verify(repository).findAll();
    }

}
