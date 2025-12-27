package com.indiaride.driver_behavior_service.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.Map;
import org.springframework.core.env.Environment;

@Component
public class BehaviorProducer {
    private static final Logger log = LoggerFactory.getLogger(BehaviorProducer.class);
    private final KafkaTemplate<String,Object> kafkaTemplate;
    private final Environment env;

    public BehaviorProducer(KafkaTemplate<String,Object> kafkaTemplate, Environment env) {
        this.kafkaTemplate = kafkaTemplate;
        this.env = env;
    }

    public void publish(String driverId, String rideId, int aggressive, int brakes, int overspeed) {
        String topic = env.getProperty("indiaride.topic.behavior.snapshot","indiaride.behavior.snapshot");
        var payload = Map.<String,Object>of(
                "driverId", driverId,
                "rideId", rideId,
                "aggressiveManeuvers", aggressive,
                "suddenBrakes", brakes,
                "overspeedEvents", overspeed,
                "timestamp", Instant.now().toString()
        );
        log.info("Publishing behavior snapshot rideId={} driverId={}", rideId, driverId);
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