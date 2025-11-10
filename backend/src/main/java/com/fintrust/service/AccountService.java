package com.fintrust.service;

import java.util.List;

import com.fintrust.dto.AccountRequest;
import com.fintrust.dto.AccountResponse;

public interface AccountService {
    AccountResponse createAccount(AccountRequest request, String username);
    AccountResponse getAccount(Long id);
    List<AccountResponse> getAccountsForCustomer(String username);
    List<AccountResponse> getPendingAccounts();
    AccountResponse approveAccount(Long id);
    AccountResponse rejectAccount(Long id);
    List<AccountResponse> getAllAccounts();
}
