package com.fintrust.repository;

import com.fintrust.model.Account;
import com.fintrust.model.Account.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(Long customerId);
    List<Account> findByStatus(AccountStatus status);
    Boolean existsByAccountNumber(String accountNumber);
}
