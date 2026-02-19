package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.entity.AuditLog;
import com.example.employee_mgmt.service.AuditService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Audit-Log-controller", description = "Audit Log APIs")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/{entityName}")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public List<AuditLog> getAllByEntity(@PathVariable String entityName) {
        return auditService.getAllAuditLogs(entityName);
    }

    @GetMapping("/{entityName}/{entityId}")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public List<AuditLog> getByEntityAndId(@PathVariable String entityName, @PathVariable Long entityId) {
        return auditService.getAuditLogs(entityName, entityId);
    }
}
