package com.courier.service;

import com.courier.dto.LoginRequest;
import com.courier.dto.LoginResponse;
import com.courier.model.UserAccount;
import com.courier.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * AuthService — replaces the static methods in courier.model.AuthSystem.
 *
 * Original static methods mapped:
 *   AuthSystem.login(user, pass)              → login(request, requiredRole)
 *   AuthSystem.signUpCustomer(user, pass)     → signUpCustomer(user, pass)
 *   AuthSystem.addEmployeeLogin(user, pass)   → addEmployeeLogin(user, pass)
 *   AuthSystem.restoreEmployeeLogin(u, p)     → handled by JPA (data persists in DB)
 *   AuthSystem.restoreCustomerLogin(u, p)     → handled by JPA (data persists in DB)
 */
@Service
public class AuthService {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private SessionService sessionService;

    /**
     * Validates credentials and role, returns a session token on success.
     * Original: AuthSystem.login(username, password) returns UserAccount or null.
     */
    public LoginResponse login(LoginRequest request, String requiredRole) {
        Optional<UserAccount> opt = userAccountRepository
                .findByUsernameAndPassword(request.getUsername(), request.getPassword());

        if (opt.isEmpty()) {
            return new LoginResponse(null, null, "Invalid credentials!");
        }

        UserAccount account = opt.get();
        if (!account.getRole().equals(requiredRole)) {
            return new LoginResponse(null, null, "Invalid " + requiredRole.toLowerCase() + " login!");
        }

        String token = sessionService.createSession(account.getUsername(), account.getRole());
        return new LoginResponse(token, account.getRole(), "Login successful!");
    }

    /**
     * Customer self-signup.
     * Original: AuthSystem.signUpCustomer(username, password)
     */
    public boolean signUpCustomer(String username, String password) {
        if (userAccountRepository.existsByUsername(username)) {
            return false;   // username already exists
        }
        UserAccount ua = new UserAccount(username, password, "CUSTOMER");
        userAccountRepository.save(ua);
        return true;
    }

    /**
     * Create employee login (called by admin when adding an employee).
     * Original: AuthSystem.addEmployeeLogin(username, password)
     */
    public void addEmployeeLogin(String username, String password) {
        if (!userAccountRepository.existsByUsername(username)) {
            UserAccount ua = new UserAccount(username, password, "EMPLOYEE");
            userAccountRepository.save(ua);
        }
    }

    /** Looks up a UserAccount by username (used internally). */
    public Optional<UserAccount> findByUsername(String username) {
        return userAccountRepository.findByUsername(username);
    }
}
