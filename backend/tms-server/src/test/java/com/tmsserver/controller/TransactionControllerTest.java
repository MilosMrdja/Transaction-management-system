package com.tmsserver.controller;


import com.tmsserver.adapter.controller.TransactionController;
import com.tmsserver.application.dto.CreateTransactionRequest;
import com.tmsserver.application.dto.TransactionResponse;
import com.tmsserver.application.service.ITransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
// Svi HTTP zahtevi idu iz istog paketa (MockMvcRequestBuilders):
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ITransactionService transactionService;

    @Test
    void getAllTransactions_ShouldReturn200() throws Exception {

        TransactionResponse response =
                new TransactionResponse(
                        1L,
                        LocalDate.now(),
                        "1122-3344",
                        "John Doe",
                        new BigDecimal("100"),
                        "Pending"
                );

        when(transactionService.getAllTransactions())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].accountHolderName")
                        .value("John Doe"));
    }

    @Test
    void getAllTransactions_ShouldReturnEmptyList() throws Exception {

        when(transactionService.getAllTransactions())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void createTransaction_ShouldReturn201() throws Exception {

        CreateTransactionRequest request =
                new CreateTransactionRequest(
                        LocalDate.now(),
                        "1122-3344",
                        "John Doe",
                        new BigDecimal("100")
                );

        TransactionResponse response =
                new TransactionResponse(
                        1L,
                        LocalDate.now(),
                        "1122-3344",
                        "John Doe",
                        new BigDecimal("100"),
                        "Pending"
                );

        when(transactionService.createTransaction(any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status")
                        .value("Pending"));
    }

    @Test
    void createTransaction_ShouldReturn400_WhenDateMissing() throws Exception {

        String json = """
        {
            "accountNumber":"1122-3344",
            "accountHolderName":"John Doe",
            "amount":100
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_ShouldReturn400_WhenHolderNameBlank() throws Exception {

        String json = """
        {
            "transactionDate":"2025-07-10",
            "accountNumber":"1122-3344",
            "accountHolderName":"",
            "amount":100
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_ShouldReturn400_WhenAccountNumberInvalid() throws Exception {

        String json = """
        {
            "transactionDate":"2025-07-10",
            "accountNumber":"123",
            "accountHolderName":"John Doe",
            "amount":100
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_ShouldReturn400_WhenAmountNegative() throws Exception {

        String json = """
        {
            "transactionDate":"2025-07-10",
            "accountNumber":"1122-3344",
            "accountHolderName":"John Doe",
            "amount":-100
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_ShouldReturn400_WhenAmountIsZero() throws Exception {

        String json = """
        {
            "transactionDate":"2025-07-10",
            "accountNumber":"1122-3344",
            "accountHolderName":"John Doe",
            "amount":0
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_ShouldReturn400_WhenDateFormatInvalid() throws Exception {

        String json = """
        {
            "transactionDate":"10-07-2025",
            "accountNumber":"1122-3344",
            "accountHolderName":"John Doe",
            "amount":100
        }
        """;

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());
    }



}