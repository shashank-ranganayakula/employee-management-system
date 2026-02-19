package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.entity.Employee;
import com.example.employee_mgmt.entity.Department;
import com.example.employee_mgmt.repository.EmployeeRepository;
import com.example.employee_mgmt.repository.DepartmentRepository;
import com.example.employee_mgmt.service.AuditService;
import com.example.employee_mgmt.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Employee-controller", description = "Employee CRUD APIs")
@SecurityRequirement(name = "bearerAuth") 
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository repo;
    private final DepartmentRepository deptRepo;
    private final AuditService auditService;

    public EmployeeController(EmployeeRepository repo, DepartmentRepository deptRepo, AuditService auditService) {
        this.repo = repo;
        this.deptRepo = deptRepo;
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','HR','ADMIN')")
    public List<Employee> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','HR','ADMIN')")
    public ResponseEntity<Employee> one(@PathVariable Long id) {
        Employee employee = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        return ResponseEntity.ok(employee);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public Employee create(@RequestBody Employee e) {
        if (e.getDepartment() != null && e.getDepartment().getId() != null) {
            Department dept = deptRepo.findById(e.getDepartment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", e.getDepartment().getId()));
            e.setDepartment(dept);
        }
        Employee saved = repo.save(e);
        auditService.logCreate("Employee", saved.getId(), saved);
        return saved;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody Employee e) {
        Employee existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        
        Employee oldState = new Employee();
        oldState.setId(existing.getId());
        oldState.setName(existing.getName());
        oldState.setEmail(existing.getEmail());
        oldState.setDepartment(existing.getDepartment());
        
        existing.setName(e.getName());
        existing.setEmail(e.getEmail());
        if (e.getDepartment() != null && e.getDepartment().getId() != null) {
            Department dept = deptRepo.findById(e.getDepartment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", e.getDepartment().getId()));
            existing.setDepartment(dept);
        }
        Employee updated = repo.save(existing);
        auditService.logUpdate("Employee", id, oldState, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Employee employee = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        auditService.logDelete("Employee", id, employee);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

