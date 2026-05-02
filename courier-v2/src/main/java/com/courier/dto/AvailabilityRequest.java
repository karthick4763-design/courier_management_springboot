package com.courier.dto;

public class AvailabilityRequest {
    private String availability;   // ON_WORK or ON_LEAVE

    public AvailabilityRequest() {}
    public AvailabilityRequest(String availability) { this.availability = availability; }

    public String getAvailability()                    { return availability; }
    public void   setAvailability(String availability) { this.availability = availability; }
}
