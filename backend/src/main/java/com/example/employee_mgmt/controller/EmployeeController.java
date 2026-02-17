package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.entity.Employee;
import com.example.employee_mgmt.entity.Department;
import com.example.employee_mgmt.repository.EmployeeRepository;
import com.example.employee_mgmt.repository.DepartmentRepository;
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

    public EmployeeController(EmployeeRepository repo, DepartmentRepository deptRepo) {
        this.repo = repo;
        this.deptRepo = deptRepo;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<Employee> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Employee> one(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Employee create(@RequestBody Employee e) {
        if (e.getDepartment() != null && e.getDepartment().getId() != null) {
            Department dept = deptRepo.findById(e.getDepartment().getId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            e.setDepartment(dept);
        }
        return repo.save(e);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody Employee e) {
        return repo.findById(id)
                .map(existing -> {
                    existing.setName(e.getName());
                    existing.setEmail(e.getEmail());
                    if (e.getDepartment() != null && e.getDepartment().getId() != null) {
                        Department dept = deptRepo.findById(e.getDepartment().getId())
                                .orElseThrow(() -> new RuntimeException("Department not found"));
                        existing.setDepartment(dept);
                    }
                    return ResponseEntity.ok(repo.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

