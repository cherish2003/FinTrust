package com.fintrust.repository;

import com.fintrust.model.Nominee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NomineeRepository extends JpaRepository<Nominee, Long> {
    Optional<Nominee> findByAccountId(Long accountId);
}
