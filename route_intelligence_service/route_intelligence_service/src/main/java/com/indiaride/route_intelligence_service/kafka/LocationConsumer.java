package com.indiaride.route_intelligence_service.kafka;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.indiaride.route_intelligence_service.service.RouteDetector;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.time.Instant;

@Component
public class LocationConsumer {
    private static final Logger log = LoggerFactory.getLogger(LocationConsumer.class);
    private final ObjectMapper mapper;
    private final RouteDetector detector;
    private final KafkaTemplate<String,Object> kafkaTemplate;

    public LocationConsumer(ObjectMapper mapper, RouteDetector detector, KafkaTemplate<String,Object> kafkaTemplate) {
        this.mapper = mapper;
        this.detector = detector;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = {"indiaride.location.events"}, groupId = "route-intel-group")
    public void onLocation(ConsumerRecord<String,String> record) {
        try {
            @SuppressWarnings("unchecked")
            Map<String,Object> payload = mapper.readValue(record.value(), Map.class);
            log.debug("Location event consumed key={} payload={}", record.key(), payload);
            if (detector.detectDeviation(payload)) {
                var evt = Map.of(
                        "driverId", payload.get("driverId"),
                        "rideId", payload.get("rideId"),
                        "location", payload.get("location"),
                        "reason", "deviation_detected",
                        "timestamp", Instant.now().toString()
                );
                kafkaTemplate.send("indiaride.route.deviation", record.key(), evt);
                log.info("Published route.deviation rideId={}", payload.get("rideId"));
            }
        } catch (Exception e) {
            log.error("Failed process location event", e);
        }
    }

    @KafkaListener(topics = {"indiaride.ride.started"}, groupId = "route-intel-group")
    public void onRideStarted(ConsumerRecord<String,String> record) {
        try {
            log.info("Ride started event consumed key={} val={}", record.key(), record.value());
        } catch (Exception e) {
            log.error("Failed process ride.started", e);
        }
    }
}