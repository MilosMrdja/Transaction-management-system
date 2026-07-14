package com.tmsserver.repository;

import com.tmsserver.domain.model.Transaction;
import com.tmsserver.domain.model.TransactionStatus;
import com.tmsserver.infrastructure.csv.CsvTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvTransactionRepositoryTest {

    @TempDir
    Path tempDir;


    CsvTransactionRepository repository;
    private Path csvFile;

    @BeforeEach
    void setUp() {

        repository = new CsvTransactionRepository();

        csvFile = tempDir.resolve("transactions.csv");

        ReflectionTestUtils.setField(
                repository,
                "csvPath",
                csvFile.toString()
        );

        repository.init();

    }
    @Test
    void shouldReadAllTransactions() {

        List<Transaction> result = repository.findAll();

        assertEquals(12, result.size());

        assertEquals(
                "Maria Johnson",
                result.getFirst().getAccountHolderName()
        );

    }
    @Test
    void shouldReturnEmptyListWhenCsvContainsOnlyHeader() throws IOException {

        Files.writeString(csvFile,
                "Transaction Date,Account Number,Account Holder Name,Amount,Status");

        List<Transaction> result = repository.findAll();

        assertTrue(result.isEmpty());

    }

    @Test
    void shouldThrowExceptionWhenCsvDoesNotExist() {

        CsvTransactionRepository repository = new CsvTransactionRepository();

        Path missingFile = tempDir.resolve("missing.csv");

        ReflectionTestUtils.setField(
                repository,
                "csvPath",
                missingFile.toString()
        );

        assertThrows(
                UncheckedIOException.class,
                repository::findAll
        );

    }

    @Test
    void shouldThrowExceptionWhenCsvIsInvalid() throws IOException {

        Files.writeString(
                csvFile,
                """
                Transaction Date,Account Number,Account Holder Name,Amount,Status
                2025-07-10,1234
                """
        );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );

    }
    @Test
    void shouldSaveTransactionSuccessfully() {

        Transaction transaction =
                new Transaction(
                        null,
                        LocalDate.now(),
                        "1111-2222",
                        "John Doe",
                        new BigDecimal("100.00"),
                        TransactionStatus.PENDING
                );

        Transaction saved =
                repository.save(transaction);

        assertNotNull(saved);

        assertNotNull(saved.getId());

        assertEquals(13L, saved.getId());

    }
}
