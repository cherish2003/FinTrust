package com.fintrust.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fintrust.dto.AccountRequest;
import com.fintrust.dto.AccountResponse;
import com.fintrust.model.Account;
import com.fintrust.model.Account.AccountStatus;
import com.fintrust.model.Account.AccountType;
import com.fintrust.model.Customer;
import com.fintrust.model.User;
import com.fintrust.repository.AccountRepository;
import com.fintrust.repository.CustomerRepository;
import com.fintrust.repository.UserRepository;
import com.fintrust.service.AccountService;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public AccountServiceImpl(AccountRepository accountRepository,
                              UserRepository userRepository,
                              CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public AccountResponse createAccount(AccountRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found for username: " + username));
        if (user.getRole() != User.Role.CUSTOMER) {
            throw new AccessDeniedException("Only customers can create accounts");
        }

        Customer customer = customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Customer profile not found for user id: " + user.getId()));

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        try {
            account.setType(AccountType.valueOf(request.getType()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid account type. Allowed: SAVINGS, TERM");
        }
        BigDecimal initial = request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO;
        account.setBalance(initial);
        account.setStatus(AccountStatus.PENDING);
        account.setCustomer(customer);
        if (request.getInterestRate() != null) {
            account.setInterestRate(request.getInterestRate());
        }
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found for id: " + id));
        return toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsForCustomer(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found for username: " + username));
        if (user.getRole() != User.Role.CUSTOMER) {
            throw new AccessDeniedException("Only customers have accounts");
        }
        Customer customer = customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("Customer profile not found for user id: " + user.getId()));
    List<Account> accounts = accountRepository.findByCustomerId(customer.getId());
    return accounts.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getPendingAccounts() {
    List<Account> accounts = accountRepository.findByStatus(AccountStatus.PENDING);
    return accounts.stream().map(this::toResponse).toList();
    }

    @Override
    public AccountResponse approveAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found for id: " + id));
        account.setStatus(AccountStatus.ACTIVE);
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    @Override
    public AccountResponse rejectAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found for id: " + id));
        account.setStatus(AccountStatus.INACTIVE); // represent rejection as INACTIVE; CLOSED reserved for later
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
    return accountRepository.findAll().stream().map(this::toResponse).toList();
    }

    private AccountResponse toResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setBalance(account.getBalance());
        response.setType(account.getType() != null ? account.getType().name() : null);
        response.setStatus(account.getStatus() != null ? account.getStatus().name() : null);
        if (account.getCustomer() != null) {
            response.setCustomerId(account.getCustomer().getId());
            response.setCustomerName(account.getCustomer().getName());
        }
        response.setInterestRate(account.getInterestRate());
        response.setCreatedAt(account.getCreatedAt());
        return response;
    }

    private String generateAccountNumber() {
        String base;
        do {
            base = String.format("%012d", (long)(Math.random() * 1_000_000_000_000L));
        } while (accountRepository.existsByAccountNumber(base));
        return base;
    }
}
