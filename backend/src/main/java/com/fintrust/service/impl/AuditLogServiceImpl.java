package com.fintrust.service.impl;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fintrust.dto.AuditLogResponse;
import com.fintrust.model.AuditLog;
import com.fintrust.repository.AuditLogRepository;
import com.fintrust.service.AuditLogService;

@Service
public class AuditLogServiceImpl implements AuditLogService {
    
    private static final Logger log = LoggerFactory.getLogger(AuditLogServiceImpl.class);
    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress, AuditLog.ActionStatus status) {
        try {
            AuditLog auditLog = new AuditLog(username, actionType, action, details, ipAddress, status);
            auditLogRepository.save(auditLog);
        } catch (Exception ex) {
            log.error("Failed to save audit log: {}", ex.getMessage());
        }
    }

    @Override
    public void logSuccess(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress) {
        log(username, actionType, action, details, ipAddress, AuditLog.ActionStatus.SUCCESS);
    }

    @Override
    public void logFailure(String username, AuditLog.ActionType actionType, String action, String details, String ipAddress, String error) {
        AuditLog auditLog = new AuditLog(username, actionType, action, details, ipAddress, AuditLog.ActionStatus.FAILURE);
        auditLog.setErrorMessage(error);
        try {
            auditLogRepository.save(auditLog);
        } catch (Exception ex) {
            log.error("Failed to save failure audit log: {}", ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getLogsByUsername(String username, Pageable pageable) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getLogsByActionType(AuditLog.ActionType actionType, Pageable pageable) {
        return auditLogRepository.findByActionTypeOrderByTimestampDesc(actionType, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getLogsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(start, end, pageable).map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        AuditLogResponse response = new AuditLogResponse();
        response.setId(log.getId());
        response.setUsername(log.getUsername());
        response.setActionType(log.getActionType().name());
        response.setAction(log.getAction());
        response.setDetails(log.getDetails());
        response.setIpAddress(log.getIpAddress());
        response.setTimestamp(log.getTimestamp());
        response.setStatus(log.getStatus().name());
        response.setErrorMessage(log.getErrorMessage());
        return response;
    }
}
