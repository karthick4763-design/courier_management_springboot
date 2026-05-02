package com.courier.controller;
import com.courier.dto.AddEmployeeRequest;
import com.courier.model.Courier;
import com.courier.model.Employee;
import com.courier.service.AdminService;
import com.courier.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private AdminService   adminService;
    @Autowired private SessionService sessionService;

    private ResponseEntity<?> checkAdmin(String token) {
        if (!sessionService.isAuthorized(token, "ADMIN")) {
            return ResponseEntity.status(403).body(Map.of("message", "Access denied. Admin login required."));
        }
        return null;
    }

    @PostMapping("/employees")
    public ResponseEntity<?> addEmployee(
            @RequestHeader("X-Auth-Token") String token,
            @RequestBody AddEmployeeRequest request) {

        ResponseEntity<?> auth = checkAdmin(token);
        if (auth != null) return auth;

        if (request.getUsername() == null || request.getUsername().isBlank() ||
            request.getPassword() == null || request.getPassword().isBlank() ||
            request.getName()     == null || request.getName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "name, username, and password are required."));
        }

        Employee emp = adminService.addEmployee(request);
        return ResponseEntity.ok(Map.of(
            "message",      "Employee Added Successfully!",
            "empId",        emp.getEmpId(),
            "name",         emp.getName(),
            "username",     emp.getUsername(),
            "pincode",      emp.getPincode(),
            "availability", emp.getAvailability()
        ));
    }

    @GetMapping("/employees")
    public ResponseEntity<?> viewEmployees(@RequestHeader("X-Auth-Token") String token) {
        ResponseEntity<?> auth = checkAdmin(token);
        if (auth != null) return auth;
        List<Employee> list = adminService.getAllEmployees();
        return list.isEmpty()
            ? ResponseEntity.ok(Map.of("message", "No employees found."))
            : ResponseEntity.ok(list);
    }

    @GetMapping("/couriers")
    public ResponseEntity<?> viewAllCouriers(
            @RequestHeader("X-Auth-Token") String token,
            @RequestParam(required = false) String status) {

        ResponseEntity<?> auth = checkAdmin(token);
        if (auth != null) return auth;

        List<Courier> list = adminService.getAllCouriers(status);
        return list.isEmpty()
            ? ResponseEntity.ok(Map.of("message", "No couriers found."))
            : ResponseEntity.ok(list);
    }

  
    @GetMapping("/couriers/export")
    public ResponseEntity<?> exportDailySummary(
            @RequestHeader("X-Auth-Token") String token,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        ResponseEntity<?> auth = checkAdmin(token);
        if (auth != null) return auth;

        if (date == null) date = LocalDate.now();

        try {
            byte[] excel = adminService.generateDailySummaryExcel(date);
            String filename = "courier-summary-" +
                    date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excel);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Failed to generate Excel: " + e.getMessage()));
        }
    }
}
