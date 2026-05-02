package com.courier.controller;

import com.courier.dto.LoginRequest;
import com.courier.dto.LoginResponse;
import com.courier.dto.RegisterCustomerRequest;
import com.courier.service.AuthService;
import com.courier.service.CustomerService;
import com.courier.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private SessionService sessionService;
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request, "ADMIN");
        if (response.getToken() == null) {
            return ResponseEntity.status(401).body(Map.of("message", response.getMessage()));
        }
        return ResponseEntity.ok(response);
    }
    @PostMapping("/employee/login")
    public ResponseEntity<?> employeeLogin(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request, "EMPLOYEE");
        if (response.getToken() == null) {
            return ResponseEntity.status(401).body(Map.of("message", response.getMessage()));
        }
        return ResponseEntity.ok(response);
    }
    @PostMapping("/customer/login")
    public ResponseEntity<?> customerLogin(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request, "CUSTOMER");
        if (response.getToken() == null) {
            return ResponseEntity.status(401).body(Map.of("message", response.getMessage()));
        }
        return ResponseEntity.ok(response);
    }

  
    @PostMapping("/customer/register")
    public ResponseEntity<?> registerCustomer(@RequestBody RegisterCustomerRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank() ||
            request.getPassword() == null || request.getPassword().isBlank() ||
            request.getName()     == null || request.getName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "username, password, and name are required."));
        }
        String result = customerService.registerCustomer(request);
        if (result.equals("Username already exists!")) {
            return ResponseEntity.status(409).body(Map.of("message", result));
        }
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("X-Auth-Token") String token) {
        sessionService.invalidateSession(token);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }
}
