package com.indiaride.audit_service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.indiaride.audit_service.model.AuditLog;
import com.indiaride.audit_service.repository.AuditLogRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AuditConsumer {
    private static final Logger log = LoggerFactory.getLogger(AuditConsumer.class);
    private final ObjectMapper mapper;
    private final AuditLogRepository repo;

    public AuditConsumer(ObjectMapper mapper, AuditLogRepository repo) {
        this.mapper = mapper;
        this.repo = repo;
    }

    @KafkaListener(topics = {"indiaride.ride.requested","indiaride.ride.accepted","indiaride.ride.started","indiaride.ride.cancelled","indiaride.ride.completed","indiaride.behavior.snapshot","indiaride.route.deviation","indiaride.ml.score","indiaride.decision"}, groupId = "audit-service-group")
    public void onAny(ConsumerRecord<String,String> record) {
        try {
            String topic = record.topic();
            String payload = record.value();
            AuditLog logEntry = new AuditLog(topic, payload, Instant.now());
            repo.save(logEntry);
            log.debug("Persisted audit for topic={} key={}", topic, record.key());
        } catch (Exception e) {
            log.error("Failed persist audit", e);
        }
    }
}