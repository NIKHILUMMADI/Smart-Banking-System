package com.smartbank.app.controller;

import com.smartbank.app.model.Account;
import com.smartbank.app.model.TransactionRecord;
import com.smartbank.app.service.BankingService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BankingApiController {

    private final BankingService bankingService;

    public BankingApiController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("customers", bankingService.getAllCustomers().size());
        payload.put("accounts", bankingService.getAllAccounts().size());
        payload.put("beneficiaries", bankingService.getAllBeneficiaries().size());
        payload.put("recentTransactions", bankingService.getApiSnapshotTransactions());
        return payload;
    }

    @GetMapping("/accounts")
    public List<Map<String, Object>> accounts() {
        List<Map<String, Object>> payload = new ArrayList<Map<String, Object>>();
        for (Account account : bankingService.getAllAccounts()) {
            Map<String, Object> entry = new LinkedHashMap<String, Object>();
            entry.put("id", account.getId());
            entry.put("accountNumber", account.getAccountNumber());
            entry.put("accountType", account.getAccountType());
            entry.put("balance", account.getBalance());
            entry.put("customerName", account.getCustomer().getFullName());
            payload.add(entry);
        }
        return payload;
    }

    @GetMapping("/accounts/{accountNumber}/transactions")
    public List<TransactionRecord> accountTransactions(@PathVariable String accountNumber) {
        return bankingService.getTransactionsForAccount(accountNumber);
    }

    @PostMapping("/accounts/deposit")
    public Map<String, Object> deposit(@RequestBody AmountRequest request) {
        Account account = bankingService.depositFunds(request.getAccountId(), request.getAmount(), request.getRemarks());
        return buildAccountResponse("Deposit successful", account);
    }

    @PostMapping("/accounts/withdraw")
    public Map<String, Object> withdraw(@RequestBody AmountRequest request) {
        Account account = bankingService.withdrawFunds(request.getAccountId(), request.getAmount(), request.getRemarks());
        return buildAccountResponse("Withdrawal successful", account);
    }

    private Map<String, Object> buildAccountResponse(String message, Account account) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("message", message);
        payload.put("accountNumber", account.getAccountNumber());
        payload.put("balance", account.getBalance());
        return payload;
    }

    public static class AmountRequest {
        private Long accountId;
        private BigDecimal amount;
        private String remarks;

        public Long getAccountId() {
            return accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }
}
