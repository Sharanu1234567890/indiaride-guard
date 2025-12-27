package com.indiaride.fraud_decision_engine.rabit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.time.Instant;

@Component
public class RabbitDecisionPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitDecisionPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final Environment env;

    public RabbitDecisionPublisher(RabbitTemplate rabbitTemplate, Environment env) {
        this.rabbitTemplate = rabbitTemplate;
        this.env = env;
    }

    public void publish(String rideId, String driverId, String action, String reason) {
        String exchange = env.getProperty("indiaride.rabbit.exchange","indiaride.decisions.exchange");
        String routingKey = env.getProperty("indiaride.rabbit.routingKeyPrefix","decision") + "." + action;
        var payload = Map.<String,Object>of(
                "rideId", rideId,
                "driverId", driverId,
                "action", action,
                "reason", reason,
                "timestamp", Instant.now().toString()
        );
        log.info("Publishing decision to RabbitMQ exchange={} rk={} rideId={} action={}", exchange, routingKey, rideId, action);
        rabbitTemplate.convertAndSend(exchange, routingKey, payload);
    }
}