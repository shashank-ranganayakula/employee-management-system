package com.example.employee_mgmt.controller;

import com.example.employee_mgmt.config.JwtService;
import com.example.employee_mgmt.entity.User;
import com.example.employee_mgmt.exception.DuplicateResourceException;
import com.example.employee_mgmt.repository.UserRepository;
import com.example.employee_mgmt.web.dto.LoginRequest;
import com.example.employee_mgmt.web.dto.LoginResponse;
import com.example.employee_mgmt.web.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(name = "Auth-controller", description = "Authentication API")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    public AuthController(AuthenticationManager authManager, 
                         JwtService jwtService,
                         UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@Validated @RequestBody LoginRequest request) {
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()
            )
        );
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, expirationMs);
    }
    
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Validated @RequestBody RegisterRequest request) {
        // Check if username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        
        // Hash the password before storing
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        
        // Set default role if not provided
        String role = request.getRole();
        if (role == null || role.isEmpty()) {
            role = "ROLE_USER";
        } else if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        
        // Create and save new user
        User newUser = new User(request.getUsername(), hashedPassword, role);
        userRepository.save(newUser);
        
        // Auto-login: generate JWT token for the new user
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()
            )
        );
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(user);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LoginResponse(token, expirationMs));
    }
    
    @PostMapping("/admin/create-user")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> createUser(@Validated @RequestBody RegisterRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserRole = auth.getAuthorities().iterator().next().getAuthority();
        
        // Check if username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        
        // Hash the password before storing
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        
        // Validate and set role
        String role = request.getRole();
        if (role == null || role.isEmpty()) {
            role = "ROLE_USER";
        } else if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        
        // Validate role is one of the allowed roles
        if (!role.equals("ROLE_ADMIN") && !role.equals("ROLE_HR") && !role.equals("ROLE_USER")) {
            return ResponseEntity.badRequest().body("Invalid role. Allowed roles: ADMIN, HR, USER");
        }
        
        // ADMIN can create any role
        if (currentUserRole.equals("ROLE_ADMIN")) {
            User newUser = new User(request.getUsername(), hashedPassword, role);
            userRepository.save(newUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("User created successfully: " + request.getUsername() + " with role " + role);
        }
        
        // HR can only create USER accounts
        if (currentUserRole.equals("ROLE_HR")) {
            if (!role.equals("ROLE_USER")) {
                throw new AccessDeniedException("HR can only create USER accounts");
            }
            User newUser = new User(request.getUsername(), hashedPassword, role);
            userRepository.save(newUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("User created successfully: " + request.getUsername() + " with role " + role);
        }
        
        throw new AccessDeniedException("Access denied");
    }
}