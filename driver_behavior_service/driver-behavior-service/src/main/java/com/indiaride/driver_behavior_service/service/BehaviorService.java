package com.indiaride.driver_behavior_service.service;


import com.indiaride.driver_behavior_service.BehaviorSnapshotRepository.BehaviorSnapshotRepository;
import com.indiaride.driver_behavior_service.kafka.BehaviorProducer;
import com.indiaride.driver_behavior_service.model.BehaviorSnapshot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BehaviorService {
    private static final Logger log = LoggerFactory.getLogger(BehaviorService.class);
    private final BehaviorSnapshotRepository repo;
    private final BehaviorProducer producer;

    public BehaviorService(BehaviorSnapshotRepository repo, BehaviorProducer producer) {
        this.repo = repo;
        this.producer = producer;
    }

    @Transactional
    public BehaviorSnapshot create(String driverId, String rideId, int aggressive, int brakes, int overspeed) {
        var snapshot = new BehaviorSnapshot(driverId, rideId, aggressive, brakes, overspeed, Instant.now());
        var saved = repo.save(snapshot);
        log.debug("Saved snapshot id={} rideId={}", saved.getId(), rideId);
        producer.publish(driverId, rideId, aggressive, brakes, overspeed);
        return saved;
    }
}