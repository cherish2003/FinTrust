package com.fintrust.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fintrust.dto.AuditLogResponse;
import com.fintrust.model.AuditLog;

public interface AuditLogService {
    void log(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress, AuditLog.ActionStatus status);
    void logSuccess(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress);
    void logFailure(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress, String error);
    Page<AuditLogResponse> getAllLogs(Pageable pageable);
    Page<AuditLogResponse> getLogsByUsername(String username, Pageable pageable);
    Page<AuditLogResponse> getLogsByActionType(AuditLog.ActionType actionType, Pageable pageable);
    Page<AuditLogResponse> getLogsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable);
}
