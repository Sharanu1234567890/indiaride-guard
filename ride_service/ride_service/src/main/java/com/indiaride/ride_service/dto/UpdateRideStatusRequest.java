package com.indiaride.ride_service.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateRideStatusRequest {
    @NotBlank
    private String rideId;
    @NotBlank
    private String status;

    public String getRideId() { return rideId; }
    public void setRideId(String rideId) { this.rideId = rideId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}