package com.indiaride.ride_service.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rides")
public class Ride {
    @Id
    private String id;

    @Column(nullable = false)
    private String passengerId;

    @Column(nullable = false)
    private String driverId;

    @Column(nullable = false)
    private String pickup;

    @Column(nullable = false)
    private String destination;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RideStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column
    private Instant updatedAt;

    public Ride() {}

    public static Ride of(String passengerId, String driverId, String pickup, String destination) {
        Ride r = new Ride();
        r.id = UUID.randomUUID().toString();
        r.passengerId = passengerId;
        r.driverId = driverId;
        r.pickup = pickup;
        r.destination = destination;
        r.status = RideStatus.REQUESTED;
        r.createdAt = Instant.now();
        return r;
    }

    // getters & setters
    public String getId() { return id; }
    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }
    public String getPickup() { return pickup; }
    public void setPickup(String pickup) { this.pickup = pickup; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public RideStatus getStatus() { return status; }
    public void setStatus(RideStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}