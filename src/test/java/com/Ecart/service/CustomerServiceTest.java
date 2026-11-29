package com.Ecart.service;

import com.Ecart.dto.CustomerResponse;
import com.Ecart.model.Customer;
import com.Ecart.model.Role;
import com.Ecart.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerServiceTest {

    @Test
    void customerListMapsEveryProfileFieldAndExcludesPassword() {
        Customer customer = new Customer();
        customer.setId(4L);
        customer.setName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPassword("encoded-password");
        customer.setPhoneNumber("555-0100");
        customer.setAddress1("1 Main Street");
        customer.setAddress2("Apt 2");
        customer.setCity("Example City");
        customer.setState("CA");
        customer.setCountry("US");
        customer.setZipCode("90210");
        customer.setRole(Role.CUSTOMER);
        customer.setActive(true);

        CustomerRepository repository = mock(CustomerRepository.class);
        when(repository.findAll()).thenReturn(List.of(customer));
        CustomerService service = new CustomerService(repository, mock(PasswordEncoder.class));

        CustomerResponse response = service.getAllCustomer().get(0);

        assertEquals(4L, response.getId());
        assertEquals("Test Customer", response.getName());
        assertEquals("customer@example.com", response.getEmail());
        assertEquals("555-0100", response.getPhoneNumber());
        assertEquals("1 Main Street", response.getAddress1());
        assertEquals("Apt 2", response.getAddress2());
        assertEquals("Example City", response.getCity());
        assertEquals("CA", response.getState());
        assertEquals("US", response.getCountry());
        assertEquals("90210", response.getZipCode());
        assertEquals("CUSTOMER", response.getRole());
        assertFalse(java.util.Arrays.stream(CustomerResponse.class.getDeclaredFields())
                .anyMatch(field -> field.getName().equals("password")));
    }
}
