package com.indiaride.driver_behavior_service.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "behavior_snapshots")
public class BehaviorSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String driverId;
    private String rideId;
    private int aggressiveManeuvers;
    private int suddenBrakes;
    private int overspeedEvents;
    private Instant capturedAt;

    protected BehaviorSnapshot() {}

    public BehaviorSnapshot(String driverId, String rideId, int aggressive, int brakes, int overspeed, Instant capturedAt) {
        this.driverId = driverId;
        this.rideId = rideId;
        this.aggressiveManeuvers = aggressive;
        this.suddenBrakes = brakes;
        this.overspeedEvents = overspeed;
        this.capturedAt = capturedAt;
    }

    // getters
    public Long getId(){return id;}
    public String getDriverId(){return driverId;}
    public String getRideId(){return rideId;}
    public int getAggressiveManeuvers(){return aggressiveManeuvers;}
    public int getSuddenBrakes(){return suddenBrakes;}
    public int getOverspeedEvents(){return overspeedEvents;}
    public Instant getCapturedAt(){return capturedAt;}
}