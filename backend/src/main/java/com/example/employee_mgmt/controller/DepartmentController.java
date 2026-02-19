package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.entity.Department;
import com.example.employee_mgmt.repository.DepartmentRepository;
import com.example.employee_mgmt.service.AuditService;
import com.example.employee_mgmt.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Department-controller", description = "Department CRUD APIs")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository repo;
    private final AuditService auditService;

    public DepartmentController(DepartmentRepository repo, AuditService auditService) {
        this.repo = repo;
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','HR','ADMIN')")
    public List<Department> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','HR','ADMIN')")
    public ResponseEntity<Department> one(@PathVariable Long id) {
        Department department = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        return ResponseEntity.ok(department);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Department create(@RequestBody Department dept) {
        Department saved = repo.save(dept);
        auditService.logCreate("Department", saved.getId(), saved);
        return saved;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Department> update(@PathVariable Long id, @RequestBody Department dept) {
        Department existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        
        Department oldState = new Department(existing.getName(), existing.getDescription());
        oldState.setId(existing.getId());
        
        existing.setName(dept.getName());
        existing.setDescription(dept.getDescription());
        Department updated = repo.save(existing);
        auditService.logUpdate("Department", id, oldState, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Department department = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        auditService.logDelete("Department", id, department);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
