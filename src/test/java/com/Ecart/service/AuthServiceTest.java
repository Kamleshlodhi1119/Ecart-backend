package com.Ecart.service;

import com.Ecart.dto.AuthResponse;
import com.Ecart.dto.LoginRequest;
import com.Ecart.model.Customer;
import com.Ecart.model.Role;
import com.Ecart.repository.CustomerRepository;
import com.Ecart.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private CustomerRepository customerRepository;
    private JwtService jwtService;
    private AuthenticationManager authenticationManager;
    private AuthService authService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authenticationManager = mock(AuthenticationManager.class);
        authService = new AuthService(
                customerRepository, passwordEncoder, jwtService, authenticationManager);

        customer = new Customer();
        customer.setId(12L);
        customer.setName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setRole(Role.CUSTOMER);
        customer.setActive(true);
        when(customerRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(jwtService.generateToken(customer)).thenReturn("jwt-token");
    }

    @Test
    void loginReturnsTokenAndRoleForAngularRoleRouting() {
        AuthResponse response = authService.login(
                new LoginRequest(customer.getEmail(), "password"));

        assertEquals("jwt-token", response.getToken());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals(customer.getId(), response.getUserId());
        assertEquals(customer.getEmail(), response.getEmail());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void loginRejectsBlockedCustomerBeforeIssuingToken() {
        customer.setActive(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new LoginRequest(customer.getEmail(), "password")));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void loginReturnsUnauthorizedForInvalidPassword() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new LoginRequest(customer.getEmail(), "wrong-password")));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }
}
