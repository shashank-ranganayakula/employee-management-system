package com.example.employee_mgmt.service;

import com.example.employee_mgmt.entity.AuditLog;
import com.example.employee_mgmt.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public void logCreate(String entityName, Long entityId, Object newEntity) {
        AuditLog log = new AuditLog(entityName, entityId, "CREATE", getCurrentUsername());
        log.setNewValue(toJson(newEntity));
        auditLogRepository.save(log);
    }

    @Transactional
    public void logUpdate(String entityName, Long entityId, Object oldEntity, Object newEntity) {
        AuditLog log = new AuditLog(entityName, entityId, "UPDATE", getCurrentUsername());
        log.setOldValue(toJson(oldEntity));
        log.setNewValue(toJson(newEntity));
        auditLogRepository.save(log);
    }

    @Transactional
    public void logDelete(String entityName, Long entityId, Object deletedEntity) {
        AuditLog log = new AuditLog(entityName, entityId, "DELETE", getCurrentUsername());
        log.setOldValue(toJson(deletedEntity));
        auditLogRepository.save(log);
    }

    public List<AuditLog> getAuditLogs(String entityName, Long entityId) {
        return auditLogRepository.findByEntityNameAndEntityId(entityName, entityId);
    }

    public List<AuditLog> getAllAuditLogs(String entityName) {
        return auditLogRepository.findByEntityNameOrderByTimestampDesc(entityName);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "system";
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return obj != null ? obj.toString() : null;
        }
    }
}
