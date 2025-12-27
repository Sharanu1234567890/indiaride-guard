package com.indiaride.audit_service.model;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String topic;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String payload;
    private Instant occurredAt;

    protected AuditLog(){}

    public AuditLog(String topic, String payload, Instant occurredAt){
        this.topic = topic;
        this.payload = payload;
        this.occurredAt = occurredAt;
    }

    // getters
    public Long getId(){return id;}
    public String getTopic(){return topic;}
    public String getPayload(){return payload;}
    public Instant getOccurredAt(){return occurredAt;}
}