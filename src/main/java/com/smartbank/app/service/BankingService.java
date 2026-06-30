package com.smartbank.app.service;

import com.smartbank.app.model.Account;
import com.smartbank.app.model.AccountType;
import com.smartbank.app.model.Beneficiary;
import com.smartbank.app.model.Customer;
import com.smartbank.app.model.TransactionRecord;
import com.smartbank.app.model.TransactionType;
import com.smartbank.app.repository.AccountRepository;
import com.smartbank.app.repository.BeneficiaryRepository;
import com.smartbank.app.repository.CustomerRepository;
import com.smartbank.app.repository.TransactionRecordRepository;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankingService {

    private static final String CASH_COUNTER = "CASH_COUNTER";
    private static final DateTimeFormatter STATEMENT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final Random random = new Random();

    public BankingService(CustomerRepository customerRepository,
                          AccountRepository accountRepository,
                          BeneficiaryRepository beneficiaryRepository,
                          TransactionRecordRepository transactionRecordRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAllByOrderByFullNameAsc();
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAllByOrderByIdDesc();
    }

    public List<Beneficiary> getAllBeneficiaries() {
        return beneficiaryRepository.findAllByOrderByIdDesc();
    }

    public List<Beneficiary> getBeneficiariesForAccount(Long accountId) {
        return beneficiaryRepository.findByOwnerAccountIdOrderByIdDesc(accountId);
    }

    public List<TransactionRecord> getRecentTransactions() {
        return transactionRecordRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<TransactionRecord> getApiSnapshotTransactions() {
        return transactionRecordRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public List<TransactionRecord> getTransactionsForAccount(String accountNumber) {
        return transactionRecordRepository.findByFromAccountNumberOrToAccountNumberOrderByCreatedAtDesc(accountNumber, accountNumber);
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
    }

    @Transactional
    public Customer createCustomer(String fullName, String email, String phoneNumber) {
        Customer customer = new Customer();
        customer.setFullName(requireText(fullName, "Customer name is required."));
        customer.setEmail(requireText(email, "Customer email is required."));
        customer.setPhoneNumber(requireText(phoneNumber, "Phone number is required."));
        return customerRepository.save(customer);
    }

    @Transactional
    public Account openAccount(Long customerId, AccountType accountType, BigDecimal openingBalance) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));

        BigDecimal normalizedBalance = defaultAmount(openingBalance);
        if (normalizedBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }
        if (accountType == null) {
            throw new IllegalArgumentException("Account type is required.");
        }

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountType(accountType);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(normalizedBalance);
        Account savedAccount = accountRepository.save(account);
        if (normalizedBalance.compareTo(BigDecimal.ZERO) > 0) {
            transactionRecordRepository.save(buildTransaction(
                    CASH_COUNTER,
                    savedAccount.getAccountNumber(),
                    normalizedBalance,
                    TransactionType.DEPOSIT,
                    "Opening balance"));
        }
        return savedAccount;
    }

    @Transactional
    public Beneficiary addBeneficiary(Long ownerAccountId, String nickname, String beneficiaryAccountNumber, String bankName) {
        Account ownerAccount = accountRepository.findById(ownerAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found."));

        String targetAccountNumber = requireText(beneficiaryAccountNumber, "Beneficiary account number is required.");
        if (ownerAccount.getAccountNumber().equals(targetAccountNumber)) {
            throw new IllegalArgumentException("You cannot add the same account as a beneficiary.");
        }

        Optional<Account> targetAccount = accountRepository.findByAccountNumber(targetAccountNumber);
        if (!targetAccount.isPresent()) {
            throw new IllegalArgumentException("Beneficiary account does not exist in the system.");
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setOwnerAccount(ownerAccount);
        beneficiary.setNickname(requireText(nickname, "Beneficiary nickname is required."));
        beneficiary.setBeneficiaryAccountNumber(targetAccountNumber);
        beneficiary.setBankName(requireText(bankName, "Bank name is required."));
        return beneficiaryRepository.save(beneficiary);
    }

    @Transactional
    public Account depositFunds(Long accountId, BigDecimal amount, String remarks) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        BigDecimal transactionAmount = validatePositiveAmount(amount, "Deposit amount must be greater than zero.");
        account.setBalance(account.getBalance().add(transactionAmount));
        Account savedAccount = accountRepository.save(account);
        transactionRecordRepository.save(buildTransaction(
                CASH_COUNTER,
                savedAccount.getAccountNumber(),
                transactionAmount,
                TransactionType.DEPOSIT,
                defaultRemark(remarks, "Cash deposit")));
        return savedAccount;
    }

    @Transactional
    public Account withdrawFunds(Long accountId, BigDecimal amount, String remarks) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        BigDecimal transactionAmount = validatePositiveAmount(amount, "Withdrawal amount must be greater than zero.");
        if (account.getBalance().compareTo(transactionAmount) < 0) {
            throw new IllegalArgumentException("Insufficient balance for withdrawal.");
        }
        account.setBalance(account.getBalance().subtract(transactionAmount));
        Account savedAccount = accountRepository.save(account);
        transactionRecordRepository.save(buildTransaction(
                savedAccount.getAccountNumber(),
                CASH_COUNTER,
                transactionAmount,
                TransactionType.WITHDRAWAL,
                defaultRemark(remarks, "Cash withdrawal")));
        return savedAccount;
    }

    @Transactional
    public void transferFunds(Long sourceAccountId, Long beneficiaryId, BigDecimal amount, String remarks) {
        Account sourceAccount = accountRepository.findById(sourceAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found."));

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary not found."));

        if (!beneficiary.getOwnerAccount().getId().equals(sourceAccount.getId())) {
            throw new IllegalArgumentException("Selected beneficiary does not belong to the chosen source account.");
        }

        BigDecimal transferAmount = validatePositiveAmount(amount, "Transfer amount must be greater than zero.");
        if (sourceAccount.getBalance().compareTo(transferAmount) < 0) {
            throw new IllegalArgumentException("Insufficient balance for this transfer.");
        }

        Account targetAccount = accountRepository.findByAccountNumber(beneficiary.getBeneficiaryAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Target account could not be found."));

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(transferAmount));
        targetAccount.setBalance(targetAccount.getBalance().add(transferAmount));
        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        String finalRemarks = defaultRemark(remarks, "Fund transfer");
        transactionRecordRepository.save(buildTransaction(
                sourceAccount.getAccountNumber(),
                targetAccount.getAccountNumber(),
                transferAmount,
                TransactionType.TRANSFER,
                finalRemarks));
        transactionRecordRepository.save(buildTransaction(
                sourceAccount.getAccountNumber(),
                targetAccount.getAccountNumber(),
                transferAmount,
                TransactionType.CREDIT,
                finalRemarks));
    }

    public String generateStatementCsv(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        List<TransactionRecord> transactions = getTransactionsForAccount(accountNumber);
        StringBuilder builder = new StringBuilder();
        builder.append("Account Number,Customer,Account Type,Current Balance\n");
        builder.append(account.getAccountNumber()).append(',')
                .append(escapeCsv(account.getCustomer().getFullName())).append(',')
                .append(account.getAccountType()).append(',')
                .append(account.getBalance()).append("\n\n");
        builder.append("Reference,Type,From,To,Amount,Remarks,Created At\n");
        for (TransactionRecord transaction : transactions) {
            builder.append(transaction.getTransactionReference()).append(',')
                    .append(transaction.getTransactionType()).append(',')
                    .append(transaction.getFromAccountNumber()).append(',')
                    .append(transaction.getToAccountNumber()).append(',')
                    .append(transaction.getAmount()).append(',')
                    .append(escapeCsv(transaction.getRemarks())).append(',')
                    .append(transaction.getCreatedAt().format(STATEMENT_DATE_FORMAT))
                    .append('\n');
        }
        return builder.toString();
    }

    private TransactionRecord buildTransaction(String fromAccountNumber,
                                               String toAccountNumber,
                                               BigDecimal amount,
                                               TransactionType transactionType,
                                               String remarks) {
        TransactionRecord record = new TransactionRecord();
        record.setTransactionReference(generateTransactionReference());
        record.setFromAccountNumber(fromAccountNumber);
        record.setToAccountNumber(toAccountNumber);
        record.setAmount(amount);
        record.setTransactionType(transactionType);
        record.setRemarks(defaultRemark(remarks, "Banking transaction"));
        return record;
    }

    private BigDecimal validatePositiveAmount(BigDecimal amount, String message) {
        BigDecimal normalizedAmount = defaultAmount(amount);
        if (normalizedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(message);
        }
        return normalizedAmount;
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private String defaultRemark(String remarks, String fallback) {
        return (remarks == null || remarks.trim().isEmpty()) ? fallback : remarks.trim();
    }

    private String escapeCsv(String value) {
        String text = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + text + "\"";
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "SB" + (10000000 + random.nextInt(90000000));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private String generateTransactionReference() {
        return "TXN" + System.currentTimeMillis() + (100 + random.nextInt(900));
    }
}
