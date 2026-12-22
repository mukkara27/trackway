package com.trackway.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trackway.api.entity.Customer;
import com.trackway.api.service.CustomerService;

@RestController
@RequestMapping(path="/api/v1")
public class CustomerRegistrationController {
	

	@Autowired
	private CustomerService customerService;
	
	
	
	@PostMapping("/register")
    public ResponseEntity<String> createCustomer(@RequestBody Customer customer) {
	
	customer.setId(null);
	   System.out.println("ENCODED PASSWORD ##########" + customer.getPassword());
       customerService.saveCustomer(customer);
		
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Account created successfully");
    }

}
