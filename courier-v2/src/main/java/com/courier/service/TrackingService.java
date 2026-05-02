package com.courier.service;

import com.courier.model.Courier;
import com.courier.model.Employee;
import com.courier.repository.CourierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class TrackingService {

    @Autowired
    private CourierRepository courierRepository;

    /** Unrestricted — used by ADMIN and EMPLOYEE */
    public Map<String, Object> trackCourier(int trackingId) {
        Optional<Courier> opt = courierRepository.findById(trackingId);
        if (opt.isEmpty()) {
            return Map.of("message", "Tracking ID not found!");
        }
        return buildResult(opt.get());
    }

    /**
     * Customer-restricted — returns data only if the courier belongs to
     * the logged-in customer. Returns an "error" key on failure so the
     * controller can pick the right HTTP status (404 vs 403).
     */
    public Map<String, Object> trackCourierForCustomer(int trackingId, String customerUsername) {
        Optional<Courier> opt = courierRepository.findById(trackingId);
        if (opt.isEmpty()) {
            return Map.of("error", "Tracking ID not found!");
        }
        Courier c = opt.get();
        if (c.getSender() == null || !c.getSender().getUsername().equals(customerUsername)) {
            return Map.of("error", "Access denied. This courier does not belong to your account.");
        }
        return buildResult(c);
    }

    /**
     * Builds the tracking result map — includes assigned employee name and phone
     * so customers can contact the delivery person directly.
     */
    private Map<String, Object> buildResult(Courier c) {
        Employee emp = c.getAssignedEmployee();
        String empName  = emp != null ? emp.getName()  : "Not assigned";
        String empPhone = emp != null ? String.valueOf(emp.getPhone()) : "—";

        // Use LinkedHashMap to preserve field order in JSON response
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("trackingID",        c.getTrackingID());
        result.put("receiverName",      c.getReceiverName());
        result.put("destination",       c.getDestination());
        result.put("weight",            c.getWeight() + " kg");
        result.put("cost",              "Rs." + c.getCost());
        result.put("status",            c.getStatus());
        result.put("deliveryEmployee",  empName);
        result.put("employeePhone",     empPhone);
        result.put("details",           c.getDetails());
        return result;
    }
}
