package com.tmsserver.infrastructure.csv;

import com.tmsserver.domain.model.Transaction;
import com.tmsserver.domain.model.TransactionStatus;
import com.tmsserver.domain.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Repository
public class CsvTransactionRepository implements TransactionRepository {
    private static final Logger log = LoggerFactory.getLogger(CsvTransactionRepository.class);

    private static final String HEADER =
            "Transaction Date,Account Number,Account Holder Name,Amount,Status";

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Value("${csv.file.path}")
    private String csvPath;

    private static final String INITIAL_CSV_CONTENT = String.join(System.lineSeparator(),
            "Transaction Date,Account Number,Account Holder Name,Amount,Status",
            "2025-03-01,7289-3445-1121,Maria Johnson,150.00,Settled",
            "2025-03-02,1122-3456-7890,John Smith,75.50,Pending",
            "2025-03-03,3344-5566-7788,Robert Chen,220.25,Settled",
            "2025-03-04,8899-0011-2233,Sarah Williams,310.75,Failed",
            "2025-03-04,9988-7766-5544,David Garcia,45.99,Pending",
            "2025-03-05,2233-4455-6677,Emily Taylor,500.00,Settled",
            "2025-03-06,1357-2468-9012,Michael Brown,99.95,Settled",
            "2025-03-07,5551-2345-6789,Jennifer Lee,175.25,Pending",
            "2025-03-08,7890-1234-5678,Thomas Wilson,62.50,Failed",
            "2025-03-08,1212-3434-5656,Jessica Martin,830.00,Settled",
            "2025-03-09,9876-5432-1011,Christopher Davis,124.75,Pending",
            "2025-03-10,4646-8282-1919,Amanda Robinson,300.50,Settled"
    );

    private Path resolvePath() {
        return Paths.get(csvPath);
    }

    @PostConstruct
    public void init(){
        Path path = resolvePath();
        try {
            if (Files.notExists(path)) {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.writeString(path, INITIAL_CSV_CONTENT + System.lineSeparator(), StandardCharsets.UTF_8);
                log.info("No CSV file found - created a new one with sample data at {}", path.toAbsolutePath());
            } else {
                log.info("Using existing CSV file at {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not initialize CSV file at " + path, e);
        }

        findAll();
    }

    @Override
    public List<Transaction> findAll() {
        lock.readLock().lock();
        try {
            List<String> lines = Files.readAllLines(resolvePath(), StandardCharsets.UTF_8);
            List<Transaction> transactions = new ArrayList<>();

            long id = 1;
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (i == 0 || line.isBlank()) {
                    continue;
                }
                transactions.add(parseLine(line, id++));
            }

            idSequence.set(id);
            return transactions;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read CSV file at " + resolvePath(), e);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Transaction save(Transaction transaction) {
        lock.writeLock().lock();
        try {
            transaction.setId(idSequence.getAndIncrement());

            String line = toCsvLine(transaction);
            Files.writeString(
                    resolvePath(),
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            return transaction;
        } catch (IOException e) {
            idSequence.decrementAndGet();
            throw new UncheckedIOException("Could not write to CSV file at " + resolvePath(), e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private Transaction parseLine(String line, long id) {
        String[] fields = line.split(",", -1);
        if (fields.length != 5) {
            throw new IllegalStateException(
                    "Malformed CSV line (expected 5 columns, got " + fields.length + "): " + line);
        }

        LocalDate date = LocalDate.parse(fields[0].trim());
        String accountNumber = fields[1].trim();
        String accountHolderName = fields[2].trim();
        BigDecimal amount = new BigDecimal(fields[3].trim());
        TransactionStatus status = TransactionStatus.fromCsvLabel(fields[4]);

        return new Transaction(id, date, accountNumber, accountHolderName, amount, status);
    }

    private String toCsvLine(Transaction transaction) {
        return String.join(",",
                transaction.getTransactionDate().toString(),
                transaction.getAccountNumber(),
                transaction.getAccountHolderName(),
                transaction.getAmount().toPlainString(),
                transaction.getStatus().getCsvLabel()
        );
    }
}
