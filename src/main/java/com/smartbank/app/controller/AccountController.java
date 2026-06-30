package com.smartbank.app.controller;

import com.smartbank.app.model.Account;
import com.smartbank.app.service.AccountService;
import com.smartbank.app.service.BankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private BankingService bankingService;

    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return accountService.saveAccount(account);
    }

    @PostMapping("/deposit")
    public Account deposit(@RequestBody Map<String, Object> request) {
        Long accountId = Long.valueOf(request.get("accountId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String remarks = request.get("remarks") != null ? request.get("remarks").toString() : null;
        return bankingService.depositFunds(accountId, amount, remarks);
    }

    @PostMapping("/withdraw")
    public Account withdraw(@RequestBody Map<String, Object> request) {
        Long accountId = Long.valueOf(request.get("accountId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String remarks = request.get("remarks") != null ? request.get("remarks").toString() : null;
        return bankingService.withdrawFunds(accountId, amount, remarks);
    }

    @PostMapping("/transfer")
    public void transfer(@RequestBody Map<String, Object> request) {
        Long sourceAccountId = Long.valueOf(request.get("sourceAccountId").toString());
        Long beneficiaryId = Long.valueOf(request.get("beneficiaryId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String remarks = request.get("remarks") != null ? request.get("remarks").toString() : null;
        bankingService.transferFunds(sourceAccountId, beneficiaryId, amount, remarks);
    }
}
