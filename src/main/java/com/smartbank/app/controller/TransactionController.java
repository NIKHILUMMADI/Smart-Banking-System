package com.smartbank.app.controller;

import com.smartbank.app.model.TransactionRecord;
import com.smartbank.app.service.BankingService;
import com.smartbank.app.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private BankingService bankingService;

    @GetMapping
    public List<TransactionRecord> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    @PostMapping
    public TransactionRecord createTransaction(@RequestBody TransactionRecord transactionRecord) {
        return transactionService.saveTransaction(transactionRecord);
    }

    @GetMapping("/history/{accountNumber}")
    public List<TransactionRecord> getTransactionHistory(@PathVariable String accountNumber) {
        return bankingService.getTransactionsForAccount(accountNumber);
    }
}
