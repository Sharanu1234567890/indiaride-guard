package com.indiaride.driver_behavior_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
//import com.indiaride.driverbehavior.service.BehaviorService;
import com.indiaride.driver_behavior_service.service.BehaviorService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class RideEventsConsumer {
    private static final Logger log = LoggerFactory.getLogger(RideEventsConsumer.class);
    private final ObjectMapper mapper;
    private final BehaviorService service;

    public RideEventsConsumer(ObjectMapper mapper, BehaviorService service) {
        this.mapper = mapper;
        this.service = service;
    }

    @KafkaListener(topics = {"indiaride.ride.accepted","indiaride.ride.started"}, groupId = "driver-behavior-service-group")
    public void onMessage(ConsumerRecord<String, String> record) {
        try {
            @SuppressWarnings("unchecked")
            Map<String,Object> payload = mapper.readValue(record.value(), Map.class);
            String rideId = (String)payload.get("rideId");
            String driverId = (String)payload.get("driverId");
            log.info("Consumed ride event topic={} rideId={} driverId={}", record.topic(), rideId, driverId);

            int base = Math.abs(rideId.hashCode());
            int aggressive = base % 3;
            int suddenBrakes = (base / 3) % 4;
            int overspeed = (base / 7) % 2;

            service.create(driverId, rideId, aggressive, suddenBrakes, overspeed);
        } catch (Exception e) {
            log.error("Failed process ride event", e);
        }
    }
}