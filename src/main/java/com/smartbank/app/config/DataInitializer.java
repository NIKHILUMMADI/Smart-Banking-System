package com.smartbank.app.config;

import com.smartbank.app.model.Account;
import com.smartbank.app.model.AccountType;
import com.smartbank.app.model.AppUser;
import com.smartbank.app.model.Beneficiary;
import com.smartbank.app.model.Customer;
import com.smartbank.app.model.UserRole;
import com.smartbank.app.repository.AppUserRepository;
import com.smartbank.app.repository.CustomerRepository;
import com.smartbank.app.service.BankingService;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(CustomerRepository customerRepository,
                                      AppUserRepository appUserRepository,
                                      BankingService bankingService) {
        return args -> {
            if (customerRepository.count() > 0) {
                return;
            }

            Customer alice = bankingService.createCustomer("Aarav Sharma", "aarav@smartbank.com", "9876543210");
            Customer priya = bankingService.createCustomer("Priya Verma", "priya@smartbank.com", "9123456780");

            Account aliceSavings = bankingService.openAccount(alice.getId(), AccountType.SAVINGS, new BigDecimal("50000.00"));
            Account priyaCurrent = bankingService.openAccount(priya.getId(), AccountType.CURRENT, new BigDecimal("35000.00"));

            Beneficiary priyaBeneficiary = bankingService.addBeneficiary(
                    aliceSavings.getId(),
                    "Priya Main",
                    priyaCurrent.getAccountNumber(),
                    "Smart Bank");
            bankingService.addBeneficiary(
                    priyaCurrent.getId(),
                    "Aarav Savings",
                    aliceSavings.getAccountNumber(),
                    "Smart Bank");
            bankingService.transferFunds(aliceSavings.getId(), priyaBeneficiary.getId(), new BigDecimal("2500.00"), "Utility payment");
            bankingService.depositFunds(aliceSavings.getId(), new BigDecimal("1500.00"), "Monthly deposit");
            bankingService.withdrawFunds(priyaCurrent.getId(), new BigDecimal("1000.00"), "ATM withdrawal");

            appUserRepository.save(createUser("admin", "admin123", UserRole.ADMIN, null));
            appUserRepository.save(createUser("aarav", "pass123", UserRole.CUSTOMER, alice));
            appUserRepository.save(createUser("priya", "pass123", UserRole.CUSTOMER, priya));
        };
    }

    private AppUser createUser(String username, String password, UserRole role, Customer customer) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setCustomer(customer);
        return user;
    }
}
