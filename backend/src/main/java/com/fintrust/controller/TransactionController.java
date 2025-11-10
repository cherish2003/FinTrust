package com.fintrust.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fintrust.dto.ApiResponse;
import com.fintrust.dto.TransactionRequest;
import com.fintrust.dto.TransactionResponse;
import com.fintrust.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(@Valid @RequestBody TransactionRequest request,
                                                                    Authentication auth) {
        log.info("Deposit attempt user={} account={} amount={}", auth.getName(), request.getAccountNumber(), request.getAmount());
        try {
            TransactionResponse resp = transactionService.deposit(request, auth.getName());
            log.info("Deposit success user={} ref={}", auth.getName(), resp.getReferenceNumber());
            return ResponseEntity.ok(new ApiResponse<>(true, "Deposit successful", resp));
        } catch (Exception ex) {
            log.error("Deposit failed user={} account={}: {}", auth.getName(), request.getAccountNumber(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(@Valid @RequestBody TransactionRequest request,
                                                                     Authentication auth) {
        log.info("Withdraw attempt user={} account={} amount={}", auth.getName(), request.getAccountNumber(), request.getAmount());
        try {
            TransactionResponse resp = transactionService.withdraw(request, auth.getName());
            log.info("Withdraw success user={} ref={}", auth.getName(), resp.getReferenceNumber());
            return ResponseEntity.ok(new ApiResponse<>(true, "Withdrawal successful", resp));
        } catch (Exception ex) {
            log.error("Withdraw failed user={} account={}: {}", auth.getName(), request.getAccountNumber(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(@Valid @RequestBody TransactionRequest request,
                                                                     Authentication auth) {
        log.debug("Transfer attempt user={} source={} target={} amount={}", auth.getName(), request.getAccountNumber(), request.getTargetAccountNumber(), request.getAmount());
        TransactionResponse resp = transactionService.transfer(request, auth.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Transfer successful", resp));
    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> history(@PathVariable String accountNumber,
                                                                          @RequestParam(required = false)
                                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                                                          @RequestParam(required = false)
                                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                                                          Authentication auth) {
        List<TransactionResponse> list = transactionService.history(accountNumber, from, to, auth.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "History retrieved", list));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> recent(Authentication auth) {
        log.debug("Recent request user={}", auth.getName());
        List<TransactionResponse> list = transactionService.recent(auth.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Recent transactions", list));
    }
}
