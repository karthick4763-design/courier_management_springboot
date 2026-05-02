package com.courier.controller;

import com.courier.dto.AvailabilityRequest;
import com.courier.dto.StatusUpdateRequest;
import com.courier.model.Courier;
import com.courier.service.EmployeeService;
import com.courier.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * EmployeeController — REST API for the EMPLOYEE panel.
 *
 * All endpoints require header: X-Auth-Token (from employee login)
 *
 * Endpoints:
 *   GET  /api/employee/deliveries                          → View assigned deliveries (Original: case 1)
 *   PUT  /api/employee/couriers/{trackingId}/status        → Update courier status    (Original: case 2)
 *   PUT  /api/employee/availability                        → Change availability      (Original: case 3)
 */
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private SessionService sessionService;

    /** Validates that the token belongs to an EMPLOYEE and returns their username. */
    private String getEmployeeUsername(String token) {
        if (!sessionService.isAuthorized(token, "EMPLOYEE")) return null;
        return sessionService.getUsernameForToken(token);
    }

    /**
     * View couriers assigned to this employee.
     * Original: case 1 — for (Courier c : couriers) { if (c.getEmployee() == currentEmp) print... }
     */
    @GetMapping("/deliveries")
    public ResponseEntity<?> viewDeliveries(@RequestHeader("X-Auth-Token") String token) {
        String username = getEmployeeUsername(token);
        if (username == null) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Access denied. Employee login required."));
        }

        List<Courier> deliveries = employeeService.getAssignedDeliveries(username);
        if (deliveries.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No deliveries assigned."));
        }
        return ResponseEntity.ok(deliveries);
    }

    /**
     * Update the status of a courier assigned to this employee.
     * Original: case 2 — c.updateStatus(newStatus) if tracking ID matches and assigned to this employee
     */
    @PutMapping("/couriers/{trackingId}/status")
    public ResponseEntity<?> updateStatus(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable int trackingId,
            @RequestBody StatusUpdateRequest request) {

        String username = getEmployeeUsername(token);
        if (username == null) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Access denied. Employee login required."));
        }

        String result = employeeService.updateCourierStatus(username, trackingId, request.getStatus());
        if (result.equals("Invalid Tracking ID!")) {
            return ResponseEntity.status(404).body(Map.of("message", result));
        }
        return ResponseEntity.ok(Map.of("message", result));
    }

    /**
     * Change this employee's availability.
     * Original: case 3 — currentEmp.setAvailability(opt == 1 ? "ON_WORK" : "ON_LEAVE")
     */
    @PutMapping("/availability")
    public ResponseEntity<?> changeAvailability(
            @RequestHeader("X-Auth-Token") String token,
            @RequestBody AvailabilityRequest request) {

        String username = getEmployeeUsername(token);
        if (username == null) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Access denied. Employee login required."));
        }

        String result = employeeService.changeAvailability(username, request.getAvailability());
        if (result.startsWith("Invalid")) {
            return ResponseEntity.badRequest().body(Map.of("message", result));
        }
        return ResponseEntity.ok(Map.of("message", result));
    }
}
