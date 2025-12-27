package com.indiaride.ride_service.service;

//import com.indiaride.rideservice.dto.CreateRideRequest;
//import com.indiaride.rideservice.dto.UpdateRideStatusRequest;
//import com.indiaride.rideservice.kafka.RideEventPublisher;
//import com.indiaride.rideservice.model.Ride;
//import com.indiaride.rideservice.model.RideStatus;
//import com.indiaride.rideservice.repository.RideRepository;
import com.indiaride.ride_service.dto.CreateRideRequest;
import com.indiaride.ride_service.dto.UpdateRideStatusRequest;
import com.indiaride.ride_service.kafka.RideEventPublisher;
import com.indiaride.ride_service.model.Ride;
import com.indiaride.ride_service.model.RideStatus;
import com.indiaride.ride_service.repository.RideRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class RideService {
    private static final Logger log = LoggerFactory.getLogger(RideService.class);
    private final RideRepository repository;
    private final RideEventPublisher publisher;

    public RideService(RideRepository repository, RideEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public Ride createRide(CreateRideRequest req) {
        var ride = Ride.of(req.getPassengerId(), req.getDriverId(), req.getPickup(), req.getDestination());
        var saved = repository.save(ride);
        log.info("Created ride id={} passenger={} driver={}", saved.getId(), saved.getPassengerId(), saved.getDriverId());
        publisher.publish(saved.getId(), saved.getDriverId(), saved.getPassengerId(), saved.getStatus());
        return saved;
    }

    @Transactional
    public Optional<Ride> updateRideStatus(UpdateRideStatusRequest req) {
        var maybe = repository.findById(req.getRideId());
        if (maybe.isEmpty()) {
            log.warn("Ride not found rideId={}", req.getRideId());
            return Optional.empty();
        }
        var ride = maybe.get();
        RideStatus newStatus = RideStatus.valueOf(req.getStatus());
        if (ride.getStatus() == RideStatus.CANCELLED || ride.getStatus() == RideStatus.COMPLETED) {
            log.warn("Cannot change terminal status rideId={} current={}", ride.getId(), ride.getStatus());
            return Optional.of(ride);
        }
        ride.setStatus(newStatus);
        ride.setUpdatedAt(Instant.now());
        var saved = repository.save(ride);
        log.info("Updated ride status rideId={} status={}", saved.getId(), saved.getStatus());
        publisher.publish(saved.getId(), saved.getDriverId(), saved.getPassengerId(), saved.getStatus());
        return Optional.of(saved);
    }
}