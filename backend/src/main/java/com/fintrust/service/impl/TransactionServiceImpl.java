package com.fintrust.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fintrust.dto.TransactionRequest;
import com.fintrust.dto.TransactionResponse;
import com.fintrust.model.Account;
import com.fintrust.model.Transaction;
import com.fintrust.repository.AccountRepository;
import com.fintrust.repository.TransactionRepository;
import com.fintrust.repository.UserRepository;
import com.fintrust.service.TransactionService;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountRepository accountRepository,
                                  UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TransactionResponse deposit(TransactionRequest request, String username) {
        log.info("=== DEPOSIT START === user={} account={} amount={}", username, request.getAccountNumber(), request.getAmount());
        try {
            Account account = findOwnedActiveAccount(username, request.getAccountNumber());
            BigDecimal amount = request.getAmount();
            if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
            BigDecimal before = account.getBalance();
            account.setBalance(account.getBalance().add(amount));
            log.info("Saving account update accountId={} beforeBalance={} afterBalance={}", account.getId(), before, account.getBalance());
            accountRepository.save(account);
            log.debug("Deposit start account={} beforeBalance={} amount={} afterBalance={}", account.getAccountNumber(), before, amount, account.getBalance());
            Transaction tx = buildTransaction(account, amount, Transaction.TransactionType.DEPOSIT, request.getDescription(), null);
            Transaction saved = persistWithUniqueReference(tx);
            log.debug("Deposit success ref={} account={} newBalance={}", saved.getReferenceNumber(), account.getAccountNumber(), account.getBalance());
            log.info("=== DEPOSIT SUCCESS === ref={} account={}", saved.getReferenceNumber(), account.getAccountNumber());
            return toResponse(saved);
        } catch (Exception ex) {
            log.error("=== DEPOSIT FAILED === user={} account={} error={}", username, request.getAccountNumber(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public TransactionResponse withdraw(TransactionRequest request, String username) {
        log.info("=== WITHDRAW START === user={} account={} amount={}", username, request.getAccountNumber(), request.getAmount());
        try {
            Account account = findOwnedActiveAccount(username, request.getAccountNumber());
            BigDecimal amount = request.getAmount();
            if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
            if (account.getBalance().compareTo(amount) < 0) throw new IllegalStateException("Insufficient funds");
            BigDecimal before = account.getBalance();
            account.setBalance(account.getBalance().subtract(amount));
            log.info("Saving account update accountId={} beforeBalance={} afterBalance={}", account.getId(), before, account.getBalance());
            accountRepository.save(account);
            log.debug("Withdraw start account={} beforeBalance={} amount={} afterBalance={}", account.getAccountNumber(), before, amount, account.getBalance());
            Transaction tx = buildTransaction(account, amount, Transaction.TransactionType.WITHDRAW, request.getDescription(), null);
            Transaction saved = persistWithUniqueReference(tx);
            log.debug("Withdraw success ref={} account={} newBalance={}", saved.getReferenceNumber(), account.getAccountNumber(), account.getBalance());
            log.info("=== WITHDRAW SUCCESS === ref={} account={}", saved.getReferenceNumber(), account.getAccountNumber());
            return toResponse(saved);
        } catch (Exception ex) {
            log.error("=== WITHDRAW FAILED === user={} account={} error={}", username, request.getAccountNumber(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public TransactionResponse transfer(TransactionRequest request, String username) {
        if (request.getTargetAccountNumber() == null || request.getTargetAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Target account number required for transfer");
        }
        Account source = findOwnedActiveAccount(username, request.getAccountNumber());
        if (source.getAccountNumber().equals(request.getTargetAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer to same account");
        }
        Account target = accountRepository.findByAccountNumber(request.getTargetAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Target account not found"));
        if (target.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Target account is not active");
        }
        BigDecimal amount = request.getAmount();
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (source.getBalance().compareTo(amount) < 0) throw new IllegalStateException("Insufficient funds");
        // Adjust balances
        source.setBalance(source.getBalance().subtract(amount));
        target.setBalance(target.getBalance().add(amount));
        Transaction outTx = buildTransaction(source, amount, Transaction.TransactionType.TRANSFER_OUT, request.getDescription(), target.getAccountNumber());
        Transaction inTx = buildTransaction(target, amount, Transaction.TransactionType.TRANSFER_IN, request.getDescription(), source.getAccountNumber());
        accountRepository.save(source);
        accountRepository.save(target);
    persistWithUniqueReference(outTx);
    persistWithUniqueReference(inTx);
    log.debug("Transfer success refOut={} refIn={} source={} target={} amount={} sourceBal={} targetBal={}",
        outTx.getReferenceNumber(), inTx.getReferenceNumber(), source.getAccountNumber(), target.getAccountNumber(), amount,
        source.getBalance(), target.getBalance());
        return toResponse(outTx);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> history(String accountNumber, LocalDateTime from, LocalDateTime to, String username) {
        Account account = findOwnedActiveAccount(username, accountNumber);
        List<Transaction> list;
        if (from != null && to != null) {
            list = transactionRepository.findByAccountIdAndTimestampBetween(account.getId(), from, to);
        } else {
            list = transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId());
        }
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> recent(String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getRole() != com.fintrust.model.User.Role.CUSTOMER) {
            return List.of();
        }
        // Fetch customer -> accounts (basic approach; could optimize with custom query)
        // We rely on AccountRepository.findByCustomerId; need customer id via account relationship
        // For simplicity, scan all accounts for this customer id.
        // (Better: add CustomerRepository.findByUserId and then AccountRepository.findByCustomerId - already available)
        // NOTE: For production, introduce a dedicated query to fetch recent tx by customer id.
        // We'll just attempt to gather by iterating accountRepository.findAll() filtering by owner username (acceptable for dev/testing size).
        List<Transaction> collected = accountRepository.findAll().stream()
                .filter(a -> a.getCustomer() != null && a.getCustomer().getUser() != null && username.equals(a.getCustomer().getUser().getUsername()))
                .flatMap(a -> transactionRepository.findByAccountIdOrderByTimestampDesc(a.getId()).stream())
                .sorted((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()))
                .limit(20)
                .toList();
        return collected.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Account findOwnedActiveAccount(String username, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            log.debug("Account {} status {} not ACTIVE for user {}", accountNumber, account.getStatus(), username);
            throw new IllegalStateException("Account not active");
        }
        String owner = account.getCustomer() != null && account.getCustomer().getUser() != null ? account.getCustomer().getUser().getUsername() : "<null>";
        if (!username.equals(owner)) {
            log.debug("Ownership mismatch user={} account={} owner={}", username, accountNumber, owner);
            throw new AccessDeniedException("Account ownership mismatch");
        }
        return account;
    }

    private Transaction buildTransaction(Account account, BigDecimal amount, Transaction.TransactionType type, String description, String targetAccountNumber) {
        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setAmount(amount);
        tx.setType(type);
        tx.setDescription(description != null ? description : "");
        tx.setReferenceNumber(generateReference());
        tx.setTargetAccountNumber(targetAccountNumber == null ? null : targetAccountNumber.trim());
        tx.setBalanceAfter(account.getBalance());
        tx.setStatus(Transaction.TransactionStatus.SUCCESS);
        tx.setTimestamp(LocalDateTime.now());
        return tx;
    }

    private String generateReference() {
        return UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20).toUpperCase();
    }

    private Transaction persistWithUniqueReference(Transaction tx) {
        int attempts = 0;
        while (attempts < 5) {
            if (tx.getReferenceNumber() == null || transactionRepository.existsByReferenceNumber(tx.getReferenceNumber())) {
                tx.setReferenceNumber(generateReference());
            }
            try {
                return transactionRepository.saveAndFlush(tx);
            } catch (org.springframework.dao.DataIntegrityViolationException ex) {
                Throwable root = ex.getRootCause();
                String rootMsg = (root != null && root.getMessage() != null) ? root.getMessage() : ex.getMessage();
                log.warn("Reference collision attempt {} for {} rootCause='{}'", attempts + 1, tx.getReferenceNumber(), rootMsg);
                tx.setReferenceNumber(null);
                attempts++;
            }
        }
        // Last attempt: ensure we have a reference
        if (tx.getReferenceNumber() == null) {
            tx.setReferenceNumber(generateReference());
        }
        try {
            return transactionRepository.saveAndFlush(tx);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            Throwable root = ex.getRootCause();
            String rootMsg = (root != null && root.getMessage() != null) ? root.getMessage() : ex.getMessage();
            log.error("Failed to persist transaction after {} attempts ref={} account={} rootCause='{}'", attempts, tx.getReferenceNumber(), tx.getAccount().getAccountNumber(), rootMsg);
            throw new IllegalStateException("Unable to persist transaction reference after retries");
        }
    }

    private TransactionResponse toResponse(Transaction tx) {
        TransactionResponse r = new TransactionResponse();
        r.setId(tx.getId());
        r.setAccountNumber(tx.getAccount().getAccountNumber());
        r.setAmount(tx.getAmount());
        r.setType(tx.getType().name());
        r.setDescription(tx.getDescription());
        r.setReferenceNumber(tx.getReferenceNumber());
        r.setTargetAccountNumber(tx.getTargetAccountNumber());
        r.setBalanceAfter(tx.getBalanceAfter());
        r.setTimestamp(tx.getTimestamp());
        r.setStatus(tx.getStatus().name());
        return r;
    }
}
