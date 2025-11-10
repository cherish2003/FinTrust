package com.fintrust.controller;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fintrust.dto.AccountStatusRequest;
import com.fintrust.dto.ApiResponse;
import com.fintrust.dto.AuditLogResponse;
import com.fintrust.model.Account;
import com.fintrust.model.AuditLog;
import com.fintrust.repository.AccountRepository;
import com.fintrust.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AccountRepository accountRepository;
    private final AuditLogService auditLogService;

    public AdminController(AccountRepository accountRepository, AuditLogService auditLogService) {
        this.accountRepository = accountRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLogResponse> logs;
        
        if (startDate != null && endDate != null) {
            logs = auditLogService.getLogsByDateRange(startDate, endDate, pageable);
        } else if (username != null && !username.isBlank()) {
            logs = auditLogService.getLogsByUsername(username, pageable);
        } else if (actionType != null && !actionType.isBlank()) {
            logs = auditLogService.getLogsByActionType(AuditLog.ActionType.valueOf(actionType), pageable);
        } else {
            logs = auditLogService.getAllLogs(pageable);
        }
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Audit logs retrieved", logs));
    }

    @PostMapping("/accounts/change-status")
    public ResponseEntity<ApiResponse<Void>> changeAccountStatus(
            @Valid @RequestBody AccountStatusRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {
        
        Account account = accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        Account.AccountStatus oldStatus = account.getStatus();
        Account.AccountStatus newStatus;
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }
        try {
            newStatus = Account.AccountStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid status: " + request.getStatus());
        }
        
        account.setStatus(newStatus);
        account.setStatusReason(request.getReason());
        account.setStatusChangedBy(auth.getName());
        account.setStatusChangedAt(LocalDateTime.now());
        accountRepository.save(account);
        
        String ipAddress = httpRequest.getRemoteAddr();
    String details = String.format("Account %s status changed from %s to %s. Reason: %s",
        account.getAccountNumber(), oldStatus, newStatus,
        request.getReason() == null || request.getReason().isBlank() ? "<none>" : request.getReason());
        auditLogService.logSuccess(auth.getName(), AuditLog.ActionType.ADMIN_ACTION,
                "CHANGE_ACCOUNT_STATUS", details, ipAddress);
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Account status updated successfully"));
    }

    @PostMapping("/accounts/suspend")
    public ResponseEntity<ApiResponse<Void>> suspendAccount(
            @Valid @RequestBody AccountStatusRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {
        
        request.setStatus("SUSPENDED");
        return changeAccountStatus(request, auth, httpRequest);
    }

    @PostMapping("/accounts/block")
    public ResponseEntity<ApiResponse<Void>> blockAccount(
            @Valid @RequestBody AccountStatusRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {
        
        request.setStatus("BLOCKED");
        return changeAccountStatus(request, auth, httpRequest);
    }

    @PostMapping("/accounts/activate")
    public ResponseEntity<ApiResponse<Void>> activateAccount(
            @Valid @RequestBody AccountStatusRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {
        
        request.setStatus("ACTIVE");
        return changeAccountStatus(request, auth, httpRequest);
    }

    @PostMapping("/accounts/close")
    public ResponseEntity<ApiResponse<Void>> closeAccount(
            @Valid @RequestBody AccountStatusRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {
        
        request.setStatus("CLOSED");
        return changeAccountStatus(request, auth, httpRequest);
    }
}
