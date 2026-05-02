package com.courier.service;

import com.courier.model.Courier;
import com.courier.model.Employee;
import com.courier.repository.CourierRepository;
import com.courier.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * EmployeeService — contains the business logic from the EMPLOYEE section of MainApp.
 *
 * Original operations mapped:
 *   case 1 → getAssignedDeliveries(username)
 *   case 2 → updateCourierStatus(username, trackingId, status)
 *   case 3 → changeAvailability(username, availability)
 */
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CourierRepository courierRepository;

    /**
     * Returns all couriers assigned to this employee.
     * Original: for (Courier c : couriers) { if (c.getEmployee() == currentEmp) print... }
     */
    public List<Courier> getAssignedDeliveries(String username) {
        Employee emp = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + username));
        return courierRepository.findByAssignedEmployee(emp);
    }

    /**
     * Updates the status of a courier that belongs to this employee.
     * Original:
     *   if (c.getTrackingID() == id && c.getEmployee() == currentEmp) {
     *       c.updateStatus(newStatus);
     *   }
     */
    public String updateCourierStatus(String username, int trackingId, String newStatus) {
        Employee emp = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + username));

        Optional<Courier> opt = courierRepository.findById(trackingId);
        if (opt.isEmpty()) {
            return "Invalid Tracking ID!";
        }

        Courier courier = opt.get();
        // Only allow update if this courier is assigned to this employee
        if (courier.getEmployee() == null ||
            courier.getEmployee().getEmpId() != emp.getEmpId()) {
            return "Invalid Tracking ID!";
        }

        courier.updateStatus(newStatus);
        courierRepository.save(courier);
        return "Status Updated!";
    }

    /**
     * Changes the employee's availability.
     * Original: currentEmp.setAvailability(opt == 1 ? "ON_WORK" : "ON_LEAVE");
     */
    public String changeAvailability(String username, String availability) {
        Employee emp = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + username));

        if (!availability.equals("ON_WORK") && !availability.equals("ON_LEAVE")) {
            return "Invalid availability. Use ON_WORK or ON_LEAVE.";
        }
        emp.setAvailability(availability);
        employeeRepository.save(emp);
        return "Availability Updated!";
    }
}
