package com.smartbank.app.repository;

import com.smartbank.app.model.TransactionRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    List<TransactionRecord> findTop10ByOrderByCreatedAtDesc();
    List<TransactionRecord> findByFromAccountNumberOrToAccountNumberOrderByCreatedAtDesc(String fromAccountNumber, String toAccountNumber);
    List<TransactionRecord> findTop5ByOrderByCreatedAtDesc();
}
