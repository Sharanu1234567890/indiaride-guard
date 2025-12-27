package com.indiaride.ride_service.repository;

//import com.indiaride.rideservice.model.Ride;
import com.indiaride.ride_service.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RideRepository extends JpaRepository<Ride, String> {}