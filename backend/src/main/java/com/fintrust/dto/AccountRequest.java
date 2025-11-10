package com.fintrust.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;

public class AccountRequest {
    
    @NotBlank(message = "Account type is required")
    private String type; // SAVINGS or TERM
    
    private BigDecimal initialBalance;
    private BigDecimal interestRate;

    public AccountRequest() {}

    public AccountRequest(String type, BigDecimal initialBalance, BigDecimal interestRate) {
        this.type = type;
        this.initialBalance = initialBalance;
        this.interestRate = interestRate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }
}
