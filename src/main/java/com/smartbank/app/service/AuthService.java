package com.smartbank.app.service;

import com.smartbank.app.model.AppUser;
import com.smartbank.app.model.UserRole;
import com.smartbank.app.repository.AppUserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;

    public AuthService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser authenticate(String username, String password) {
        Optional<AppUser> user = appUserRepository.findByUsername(username);
        if (!user.isPresent()) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        AppUser authenticatedUser = user.get();
        if (!authenticatedUser.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return authenticatedUser;
    }

    public boolean isAdmin(AppUser appUser) {
        return appUser != null && appUser.getRole() == UserRole.ADMIN;
    }
}
