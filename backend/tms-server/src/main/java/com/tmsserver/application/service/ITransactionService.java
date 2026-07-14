package com.tmsserver.application.service;

import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;

import java.util.List;

public interface ITransactionService {
    List<TransactionResponse> getAllTransactions();
    TransactionResponse createTransaction(CreateTransactionRequest request);
}
