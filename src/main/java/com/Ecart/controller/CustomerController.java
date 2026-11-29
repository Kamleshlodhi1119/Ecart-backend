package com.Ecart.controller;

import com.Ecart.dto.RegisterRequest;
import com.Ecart.dto.CustomerResponse;
import com.Ecart.model.Customer;
import com.Ecart.service.CustomerService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin( origins = { "http://localhost:4200", "https://ecartbackend-putq.onrender.com" }, allowCredentials = "true" )
@RestController
@RequestMapping("/api/auth/customers")
public class CustomerController {

    private final CustomerService customerService;
     public CustomerController(CustomerService customerService) {
	 	super();
	 	this.customerService = customerService;
	 }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomer(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @GetMapping("/getallUser")
    public List<CustomerResponse> getAllUsers() {
        return customerService.getAllCustomer();
    }

    @GetMapping("/me")
    public ResponseEntity<?> getLoggedInCustomer(@AuthenticationPrincipal Customer customer) {
        if (customer == null) {
            return ResponseEntity.status(401).body("No customer logged in");
        }
        return ResponseEntity.ok(CustomerResponse.from(customer));
    }
}
