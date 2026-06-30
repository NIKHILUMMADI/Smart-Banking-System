package com.smartbank.app.service;

import com.smartbank.app.model.TransactionRecord;
import com.smartbank.app.repository.TransactionRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    public List<TransactionRecord> getAllTransactions() {
        return transactionRecordRepository.findAll();
    }

    public TransactionRecord saveTransaction(TransactionRecord transactionRecord) {
        return transactionRecordRepository.save(transactionRecord);
    }
}
