package com.indiaride.ride_service.dto;


import jakarta.validation.constraints.NotBlank;

public class CreateRideRequest {
    @NotBlank
    private String passengerId;
    @NotBlank
    private String driverId;
    @NotBlank
    private String pickup;
    @NotBlank
    private String destination;

    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }
    public String getPickup() { return pickup; }
    public void setPickup(String pickup) { this.pickup = pickup; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
}