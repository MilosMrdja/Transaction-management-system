package com.tmsserver.domain.repository;

import com.tmsserver.domain.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    List<Transaction> findAll();

    Transaction save(Transaction transaction);
}
