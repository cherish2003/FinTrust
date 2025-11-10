package com.fintrust.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fintrust.dto.AccountRequest;
import com.fintrust.dto.AccountResponse;
import com.fintrust.dto.ApiResponse;
import com.fintrust.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(@Valid @RequestBody AccountRequest request,
                                                                      Authentication authentication) {
        String username = authentication.getName();
        try {
            AccountResponse response = accountService.createAccount(request, username);
            return ResponseEntity.ok(new ApiResponse<>(true, "Account creation request submitted", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> myAccounts(Authentication authentication) {
        String username = authentication.getName();
        List<AccountResponse> accounts = accountService.getAccountsForCustomer(username);
        return ResponseEntity.ok(new ApiResponse<>(true, "Accounts retrieved", accounts));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> pendingAccounts() {
        List<AccountResponse> accounts = accountService.getPendingAccounts();
        return ResponseEntity.ok(new ApiResponse<>(true, "Pending accounts retrieved", accounts));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<AccountResponse>> approve(@PathVariable Long id) {
        AccountResponse response = accountService.approveAccount(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Account approved", response));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<AccountResponse>> reject(@PathVariable Long id) {
        AccountResponse response = accountService.rejectAccount(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Account rejected", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponse>>> allAccounts() {
        List<AccountResponse> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(new ApiResponse<>(true, "All accounts retrieved", accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> get(@PathVariable Long id) {
        AccountResponse response = accountService.getAccount(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Account retrieved", response));
    }
}
