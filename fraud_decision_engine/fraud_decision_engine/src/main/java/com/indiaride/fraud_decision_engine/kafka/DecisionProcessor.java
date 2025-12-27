package com.indiaride.fraud_decision_engine.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.indiaride.fraud_decision_engine.rabit.RabbitDecisionPublisher;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
//import com.indiaride.decision.rabbit.RabbitDecisionPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DecisionProcessor {
    private static final Logger log = LoggerFactory.getLogger(DecisionProcessor.class);
    private final ObjectMapper mapper;
    private final DecisionPublisher kafkaPublisher;
    private final RabbitDecisionPublisher rabbitPublisher;

    private final ConcurrentHashMap<String, Map<String,Object>> store = new ConcurrentHashMap<>();

    public DecisionProcessor(ObjectMapper mapper, DecisionPublisher kafkaPublisher, RabbitDecisionPublisher rabbitPublisher) {
        this.mapper = mapper;
        this.kafkaPublisher = kafkaPublisher;
        this.rabbitPublisher = rabbitPublisher;
    }

    @KafkaListener(topics = {"indiaride.behavior.snapshot"}, groupId = "fraud-decision-group")
    public void onBehavior(ConsumerRecord<String,String> record) {
        try {
            @SuppressWarnings("unchecked")
            Map<String,Object> payload = mapper.readValue(record.value(), Map.class);
            String rideId = (String) payload.get("rideId");
            String driverId = (String) payload.get("driverId");
            log.info("Behavior event rideId={} driverId={}", rideId, driverId);
            store.putIfAbsent(rideId, new java.util.concurrent.ConcurrentHashMap<>());
            store.get(rideId).put("behavior", payload);
            evaluate(rideId);
        } catch (Exception e) {
            log.error("Failed onBehavior", e);
        }
    }

    @KafkaListener(topics = {"indiaride.route.deviation"}, groupId = "fraud-decision-group")
    public void onRoute(ConsumerRecord<String,String> record) {
        try {
            @SuppressWarnings("unchecked")
            Map<String,Object> payload = mapper.readValue(record.value(), Map.class);
            String rideId = (String) payload.get("rideId");
            String driverId = (String) payload.get("driverId");
            log.info("Route deviation rideId={} driverId={}", rideId, driverId);
            publishDecision(rideId, driverId, "WARN", "route_deviation");
        } catch (Exception e) {
            log.error("Failed onRoute", e);
        }
    }

    @KafkaListener(topics = {"indiaride.ml.score"}, groupId = "fraud-decision-group")
    public void onMl(ConsumerRecord<String,String> record) {
        try {
            @SuppressWarnings("unchecked")
            Map<String,Object> payload = mapper.readValue(record.value(), Map.class);
            String rideId = (String) payload.get("rideId");
            String driverId = (String) payload.get("driverId");
            double score = Double.parseDouble(payload.get("score").toString());
            log.info("ML score rideId={} driverId={} score={}", rideId, driverId, score);
            if (score > 0.8) {
                publishDecision(rideId, driverId, "BLOCK", "high_ml_score");
                return;
            }
            store.putIfAbsent(rideId, new java.util.concurrent.ConcurrentHashMap<>());
            store.get(rideId).put("ml", score);
            evaluate(rideId);
        } catch (Exception e) {
            log.error("Failed onMl", e);
        }
    }

    private void evaluate(String rideId) {
        var s = store.get(rideId);
        if (s == null) return;
        if (!s.containsKey("ml") || !s.containsKey("behavior")) return;
        double score = Double.parseDouble(s.get("ml").toString());
        @SuppressWarnings("unchecked")
        Map<String,Object> behavior = (Map<String,Object>) s.get("behavior");
        int aggressive = Integer.parseInt(behavior.get("aggressiveManeuvers").toString());
        if (score > 0.6 && aggressive > 1) {
            publishDecision(rideId, (String)behavior.get("driverId"), "WARN", "combined_risk");
        } else {
            publishDecision(rideId, (String)behavior.get("driverId"), "ALLOW", "ok");
        }
        store.remove(rideId);
    }

    private void publishDecision(String rideId, String driverId, String action, String reason) {
        // publish to Kafka (stream/audit) and RabbitMQ (point-to-point)
        kafkaPublisher.publishKafka(rideId, driverId, action, reason);
        rabbitPublisher.publish(rideId, driverId, action, reason);
    }
}