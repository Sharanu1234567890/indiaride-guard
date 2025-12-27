package com.indiaride.ride_service.kafka;

//import com.indiaride.rideservice.model.RideStatus;
import com.indiaride.ride_service.model.RideStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;

import java.time.Instant;
import java.util.Map;

@Component
public class RideEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RideEventPublisher.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Environment env;

    public RideEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, Environment env) {
        this.kafkaTemplate = kafkaTemplate;
        this.env = env;
    }

    private String topicFor(RideStatus s) {
        return switch (s) {
            case REQUESTED -> env.getProperty("indiaride.topic.ride.requested","indiaride.ride.requested");
            case ACCEPTED -> env.getProperty("indiaride.topic.ride.accepted","indiaride.ride.accepted");
            case STARTED -> env.getProperty("indiaride.topic.ride.started","indiaride.ride.started");
            case CANCELLED -> env.getProperty("indiaride.topic.ride.cancelled","indiaride.ride.cancelled");
            case COMPLETED -> env.getProperty("indiaride.topic.ride.completed","indiaride.ride.completed");
        };
    }

    public void publish(String rideId, String driverId, String passengerId, RideStatus status) {
        var topic = topicFor(status);
        var payload = Map.<String,Object>of(
                "rideId", rideId,
                "driverId", driverId,
                "passengerId", passengerId,
                "status", status.name(),
                "timestamp", Instant.now().toString()
        );
        log.info("Publishing ride event topic={} rideId={} status={}", topic, rideId, status);
        kafkaTemplate.send(topic, rideId, payload)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.debug("Published ride event rideId={}", rideId);
                    } else {
                        log.error("Failed publish ride event rideId={} err={}", rideId, ex.getMessage(), ex);
                    }
                });

    }
}