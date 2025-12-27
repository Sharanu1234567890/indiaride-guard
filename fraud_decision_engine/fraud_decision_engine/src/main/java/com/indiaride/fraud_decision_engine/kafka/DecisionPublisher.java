package com.indiaride.fraud_decision_engine.kafka;

//import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.Map;

@Component
public class DecisionPublisher {
    private static final Logger log = LoggerFactory.getLogger(DecisionPublisher.class);
    private final KafkaTemplate<String,Object> kafkaTemplate;
    private final Environment env;

    public DecisionPublisher(KafkaTemplate<String,Object> kafkaTemplate, Environment env) {
        this.kafkaTemplate = kafkaTemplate;
        this.env = env;
    }

    public void publishKafka(String rideId, String driverId, String action, String reason) {
        var topic = env.getProperty("indiaride.topic.decision", "indiaride.decision");
        var payload = Map.<String,Object>of(
                "rideId", rideId,
                "driverId", driverId,
                "action", action,
                "reason", reason,
                "timestamp", Instant.now().toString()
        );
        log.info("Publishing decision to Kafka rideId={} action={}", rideId, action);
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