package com.Ecart.controller;

import com.Ecart.dto.LoginRequest;
import com.Ecart.dto.RegisterRequest;
import com.Ecart.dto.AuthResponse;
import com.Ecart.dto.CustomerResponse;
import com.Ecart.service.AuthService;
import com.Ecart.model.Customer;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin( origins = { "http://localhost:4200", "https://ecartbackend-putq.onrender.com" }, allowCredentials = "true" )
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
     public AuthController(AuthService authService) {
 	super();
 	this.authService = authService;
 }
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }


    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("status", "success", "message", "Logged out successfully!"));
    }

    @GetMapping("/check-session")
    public ResponseEntity<?> checkSession(@AuthenticationPrincipal Customer customer) {
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No active session");
        }
        return ResponseEntity.ok(CustomerResponse.from(customer));
    }

    @GetMapping("/current-customer")
    public ResponseEntity<?> getCurrentCustomer(@AuthenticationPrincipal Customer customer) {
        if (customer == null) {
            return ResponseEntity.status(401).body(Map.of("status", "error", "message", "Not logged in!"));
        }
        return ResponseEntity.ok(CustomerResponse.from(customer));
    }
    
    @GetMapping("/check-customer")
    public ResponseEntity<?> getCurrentCustomerCheck(@AuthenticationPrincipal Customer customer) {
        if (customer == null) {
            return ResponseEntity.status(401).body(Map.of("status", "error", "message", "Not logged in!"));
        }
        return ResponseEntity.ok(CustomerResponse.from(customer));
    }
}
