package com.Ecart.service;

import com.Ecart.dto.AuthResponse;
import com.Ecart.dto.LoginRequest;
import com.Ecart.dto.RegisterRequest;
import com.Ecart.model.Customer;
import com.Ecart.model.Role;
import com.Ecart.repository.CustomerRepository;
import com.Ecart.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

	public AuthResponse register(RegisterRequest request) {
		if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already registered");
        }
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress1(request.getAddress1());
        customer.setAddress2(request.getAddress2());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setCountry(request.getCountry());
        customer.setZipCode(request.getZipCode());
        customer.setRole(Role.CUSTOMER);
        
        customerRepository.save(customer);
        
        AuthResponse response = new AuthResponse();
        response.setUserId(customer.getId());
        response.setEmail(customer.getEmail());
        response.setName(customer.getName());
        response.setRole(customer.getRole().name());
        return response;
    }
    
    public AuthResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Account is blocked. Contact an administrator.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password", exception);
        }

        String jwtToken = jwtService.generateToken(customer);
        AuthResponse response = new AuthResponse();
        response.setToken(jwtToken);
        response.setEmail(customer.getEmail());
        response.setName(customer.getName());
        response.setUserId(customer.getId());
        response.setRole(customer.getRole().name());
        return response;
    }
}