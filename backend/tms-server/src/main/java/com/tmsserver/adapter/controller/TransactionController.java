package com.tmsserver.adapter.controller;

import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("api/transactions")
@RestController
@RequiredArgsConstructor
public class TransactionController {

    private final com.tmsserver.application.service.ITransactionService transactionService;

    /**
     * GET /transactions
     * Returns every transaction currently stored in the CSV file.
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    /**
     * POST /transactions
     * Adds a new transaction. The status field is not accepted from the
     * client - it is randomly assigned by the server, per the spec.
     */
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransaction(request));
    }
}
