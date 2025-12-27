package com.indiaride.ride_service.controller;


import com.indiaride.ride_service.dto.CreateRideRequest;
import com.indiaride.ride_service.dto.UpdateRideStatusRequest;
import com.indiaride.ride_service.model.Ride;
import com.indiaride.ride_service.service.RideService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rides")
public class RideController {
    private static final Logger log = LoggerFactory.getLogger(RideController.class);
    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    public ResponseEntity<Ride> createRide(@Validated @RequestBody CreateRideRequest req) {
        var r = rideService.createRide(req);
        log.debug("createRide => rideId={}", r.getId());
        return ResponseEntity.ok(r);
    }

    @PostMapping("/status")
    public ResponseEntity<?> updateStatus(@Validated @RequestBody UpdateRideStatusRequest req) {
        var maybe = rideService.updateRideStatus(req);
        return maybe.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}