package com.indiaride.audit_service.repository;

//import com.indiaride.audit.model.AuditLog;
import com.indiaride.audit_service.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}