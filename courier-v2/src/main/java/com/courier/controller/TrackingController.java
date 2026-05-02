package com.courier.controller;

import com.courier.service.SessionService;
import com.courier.service.TrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * TrackingController — role-based access:
 *   ADMIN / EMPLOYEE : can track ANY courier
 *   CUSTOMER         : can only track their OWN couriers (ownership check)
 *   No token         : 401 Unauthorized
 */
@RestController
@RequestMapping("/api/track")
public class TrackingController {

    @Autowired private TrackingService trackingService;
    @Autowired private SessionService  sessionService;

    @GetMapping("/{trackingId}")
    public ResponseEntity<?> trackCourier(
            @PathVariable int trackingId,
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {

        String role     = sessionService.getRoleForToken(token);
        String username = sessionService.getUsernameForToken(token);

        if (role == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "You must be logged in to track a courier."));
        }

        if ("CUSTOMER".equals(role)) {
            Map<String, Object> result = trackingService.trackCourierForCustomer(trackingId, username);
            if (result.containsKey("error")) {
                int status = result.get("error").equals("Tracking ID not found!") ? 404 : 403;
                return ResponseEntity.status(status).body(Map.of("message", result.get("error")));
            }
            return ResponseEntity.ok(result);
        }

        // ADMIN or EMPLOYEE — unrestricted
        Map<String, Object> result = trackingService.trackCourier(trackingId);
        if (result.containsKey("message") && result.get("message").equals("Tracking ID not found!")) {
            return ResponseEntity.status(404).body(result);
        }
        return ResponseEntity.ok(result);
    }
}
