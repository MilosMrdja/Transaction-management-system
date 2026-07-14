package com.tmsserver.application.service.impl;

import com.tmsserver.adapter.exception.BadRequestError;
import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;
import com.tmsserver.application.mapper.TransactionMapper;
import com.tmsserver.domain.model.Transaction;
import com.tmsserver.domain.model.TransactionStatus;
import com.tmsserver.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
@Service
public class TransactionServiceImpl implements com.tmsserver.application.service.ITransactionService{

    private static final TransactionStatus[] STATUSES = TransactionStatus.values();

    private final TransactionRepository repository;
    private final TransactionMapper mapper;
    private final Random random = new Random();

    @Override
    public List<TransactionResponse> getAllTransactions() {
        return mapper.toResponseList(repository.findAll());
    }

    @Override
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        LocalDate today = LocalDate.now();
        LocalDate minAllowedDate = today.minusYears(2);

        if (request.getTransactionDate().isAfter(today)) {
            throw new BadRequestError("Transaction date cannot be in the future.");
        }
        if (request.getTransactionDate().isBefore(minAllowedDate)) {
            throw new BadRequestError("Transaction date is too far in the past. Maximum allowed is 2 years ago.");
        }

        TransactionStatus randomStatus = STATUSES[random.nextInt(STATUSES.length)];
        Transaction transaction = mapper.toDomain(request);
        transaction.setStatus(randomStatus);

        return mapper.toResponse(repository.save(transaction));
    }
}
