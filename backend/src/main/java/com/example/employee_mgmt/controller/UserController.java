package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.entity.User;
import com.example.employee_mgmt.exception.ResourceNotFoundException;
import com.example.employee_mgmt.repository.UserRepository;
import com.example.employee_mgmt.web.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "User-controller", description = "User Management APIs")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<UserDTO> getAllUsers() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserRole = auth.getAuthorities().iterator().next().getAuthority();
        
        // ADMIN sees all users, HR sees HR and USER only
        if (currentUserRole.equals("ROLE_ADMIN")) {
            return userRepository.findAll().stream()
                    .map(user -> new UserDTO(user.getId(), user.getUsername(), user.getRole()))
                    .collect(Collectors.toList());
        } else if (currentUserRole.equals("ROLE_HR")) {
            return userRepository.findAll().stream()
                    .filter(user -> !user.getRole().equals("ROLE_ADMIN"))
                    .map(user -> new UserDTO(user.getId(), user.getUsername(), user.getRole()))
                    .collect(Collectors.toList());
        }
        
        throw new AccessDeniedException("Access denied");
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        String currentUserRole = auth.getAuthorities().iterator().next().getAuthority();
        
        User userToDelete = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        // Cannot delete yourself
        if (userToDelete.getUsername().equals(currentUsername)) {
            return ResponseEntity.badRequest().body("Cannot delete your own account");
        }
        
        // ADMIN can delete anyone
        if (currentUserRole.equals("ROLE_ADMIN")) {
            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        }
        
        // HR can delete HR and USER, but not ADMIN
        if (currentUserRole.equals("ROLE_HR")) {
            if (userToDelete.getRole().equals("ROLE_ADMIN")) {
                throw new AccessDeniedException("HR cannot delete ADMIN users");
            }
            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        }
        
        throw new AccessDeniedException("Access denied");
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Validated @RequestBody RegisterRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserRole = auth.getAuthorities().iterator().next().getAuthority();
        
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        String oldRole = existingUser.getRole();
        
        // Validate role
        String newRole = request.getRole();
        if (newRole != null && !newRole.isEmpty()) {
            if (!newRole.startsWith("ROLE_")) {
                newRole = "ROLE_" + newRole;
            }
            
            // ADMIN can edit all roles
            if (currentUserRole.equals("ROLE_ADMIN")) {
                existingUser.setRole(newRole);
            }
            // HR cannot change roles or edit ADMIN users
            else if (currentUserRole.equals("ROLE_HR")) {
                if (oldRole.equals("ROLE_ADMIN")) {
                    throw new AccessDeniedException("HR cannot edit ADMIN users");
                }
                // HR cannot change roles, only password
                if (!newRole.equals(oldRole)) {
                    throw new AccessDeniedException("HR cannot change user roles");
                }
            } else {
                throw new AccessDeniedException("Access denied");
            }
        }
        
        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            String hashedPassword = passwordEncoder.encode(request.getPassword());
            existingUser.setPassword(hashedPassword);
        }
        
        // Update username if provided
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            existingUser.setUsername(request.getUsername());
        }
        
        User updated = userRepository.save(existingUser);
        return ResponseEntity.ok(new UserDTO(updated.getId(), updated.getUsername(), updated.getRole()));
    }

    // DTO to avoid exposing password
    public static class UserDTO {
        private Long id;
        private String username;
        private String role;

        public UserDTO(Long id, String username, String role) {
            this.id = id;
            this.username = username;
            this.role = role;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }
}
