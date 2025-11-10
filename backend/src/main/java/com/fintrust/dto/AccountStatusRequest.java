package com.fintrust.dto;

import jakarta.validation.constraints.NotBlank;

public class AccountStatusRequest {
    @NotBlank(message = "Account number is required")
    private String accountNumber;
    
    private String status;
    
    private String reason;

    public AccountStatusRequest() {}

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
