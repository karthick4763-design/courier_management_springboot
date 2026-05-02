package com.courier.controller;

import com.courier.dto.BookCourierRequest;
import com.courier.model.Courier;
import com.courier.service.CustomerService;
import com.courier.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private SessionService sessionService;

    private String getCustomerUsername(String token) {
        if (!sessionService.isAuthorized(token, "CUSTOMER")) return null;
        return sessionService.getUsernameForToken(token);
    }

    @PostMapping("/couriers")
    public ResponseEntity<?> bookCourier(
            @RequestHeader("X-Auth-Token") String token,
            @RequestBody BookCourierRequest request) {

        String username = getCustomerUsername(token);
        if (username == null) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Access denied. Customer login required."));
        }

        if (request.getReceiverName() == null || request.getReceiverName().isBlank() ||
            request.getDestination()  == null || request.getDestination().isBlank() ||
            request.getWeight() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "receiverName, destination, destinationPincode and weight are required."));
        }

        Map<String, Object> result = customerService.bookCourier(username, request);
        if (result.containsKey("error")) {
            return ResponseEntity.status(503).body(Map.of("message", result.get("error")));
        }
        return ResponseEntity.ok(result);
    }
    @GetMapping("/couriers")
    public ResponseEntity<?> viewMyCouriers(@RequestHeader("X-Auth-Token") String token) {
        String username = getCustomerUsername(token);
        if (username == null) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Access denied. Customer login required."));
        }

        List<Courier> couriers = customerService.getMyCouriers(username);
        if (couriers.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No couriers found."));
        }
        return ResponseEntity.ok(couriers);
    }
}
