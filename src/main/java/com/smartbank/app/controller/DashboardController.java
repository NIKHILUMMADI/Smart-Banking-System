package com.smartbank.app.controller;

import com.smartbank.app.model.AccountType;
import com.smartbank.app.model.AppUser;
import com.smartbank.app.service.AuthService;
import com.smartbank.app.service.BankingService;
import java.math.BigDecimal;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    private final BankingService bankingService;
    private final AuthService authService;

    public DashboardController(BankingService bankingService, AuthService authService) {
        this.bankingService = bankingService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        AppUser user = requireUser(session);
        model.addAttribute("loggedInUser", user);
        model.addAttribute("isAdmin", authService.isAdmin(user));
        model.addAttribute("customers", bankingService.getAllCustomers());
        model.addAttribute("accounts", bankingService.getAllAccounts());
        model.addAttribute("beneficiaries", bankingService.getAllBeneficiaries());
        model.addAttribute("recentTransactions", bankingService.getRecentTransactions());
        model.addAttribute("accountTypes", AccountType.values());
        return "index";
    }

    @GetMapping("/accounts/{accountNumber}/transactions")
    public String transactions(@PathVariable String accountNumber, Model model, HttpSession session) {
        model.addAttribute("loggedInUser", requireUser(session));
        model.addAttribute("accountNumber", accountNumber);
        model.addAttribute("transactions", bankingService.getTransactionsForAccount(accountNumber));
        return "transactions";
    }

    @GetMapping("/accounts/{accountNumber}/statement")
    public ResponseEntity<byte[]> statement(@PathVariable String accountNumber, HttpSession session) {
        requireUser(session);
        String content = bankingService.generateStatementCsv(accountNumber);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + accountNumber + "-statement.csv")
                .body(content.getBytes());
    }

    @PostMapping("/customers")
    public String createCustomer(@RequestParam String fullName,
                                 @RequestParam String email,
                                 @RequestParam String phoneNumber,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> bankingService.createCustomer(fullName, email, phoneNumber),
                redirectAttributes,
                "Customer created successfully.",
                "/dashboard");
    }

    @PostMapping("/accounts")
    public String createAccount(@RequestParam Long customerId,
                                @RequestParam AccountType accountType,
                                @RequestParam BigDecimal openingBalance,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> bankingService.openAccount(customerId, accountType, openingBalance),
                redirectAttributes,
                "Account opened successfully.",
                "/dashboard");
    }

    @PostMapping("/beneficiaries")
    public String addBeneficiary(@RequestParam Long ownerAccountId,
                                 @RequestParam String nickname,
                                 @RequestParam String beneficiaryAccountNumber,
                                 @RequestParam String bankName,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> bankingService.addBeneficiary(ownerAccountId, nickname, beneficiaryAccountNumber, bankName),
                redirectAttributes,
                "Beneficiary added successfully.",
                "/dashboard");
    }

    @PostMapping("/deposits")
    public String deposit(@RequestParam Long accountId,
                          @RequestParam BigDecimal amount,
                          @RequestParam(required = false) String remarks,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> bankingService.depositFunds(accountId, amount, remarks),
                redirectAttributes,
                "Deposit completed successfully.",
                "/dashboard");
    }

    @PostMapping("/withdrawals")
    public String withdraw(@RequestParam Long accountId,
                           @RequestParam BigDecimal amount,
                           @RequestParam(required = false) String remarks,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> bankingService.withdrawFunds(accountId, amount, remarks),
                redirectAttributes,
                "Withdrawal completed successfully.",
                "/dashboard");
    }

    @PostMapping("/transfers")
    public String transfer(@RequestParam Long sourceAccountId,
                           @RequestParam Long beneficiaryId,
                           @RequestParam BigDecimal amount,
                           @RequestParam(required = false) String remarks,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        requireUser(session);
        return executeAction(() -> {
                    bankingService.transferFunds(sourceAccountId, beneficiaryId, amount, remarks);
                    return null;
                },
                redirectAttributes,
                "Transfer completed successfully.",
                "/dashboard");
    }

    private AppUser requireUser(HttpSession session) {
        Object user = session.getAttribute("loggedInUser");
        if (!(user instanceof AppUser)) {
            throw new IllegalStateException("Session expired. Please log in again.");
        }
        return (AppUser) user;
    }

    private String executeAction(Action action,
                                 RedirectAttributes redirectAttributes,
                                 String successMessage,
                                 String redirectPath) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute("successMessage", successMessage);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + redirectPath;
    }

    private interface Action {
        Object run();
    }
}
