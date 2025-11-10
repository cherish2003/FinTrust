package com.fintrust.service;

import java.time.LocalDateTime;
import java.util.List;

import com.fintrust.dto.TransactionRequest;
import com.fintrust.dto.TransactionResponse;

public interface TransactionService {
    TransactionResponse deposit(TransactionRequest request, String username);
    TransactionResponse withdraw(TransactionRequest request, String username);
    TransactionResponse transfer(TransactionRequest request, String username);
    List<TransactionResponse> history(String accountNumber, LocalDateTime from, LocalDateTime to, String username);
    List<TransactionResponse> recent(String username);
}
