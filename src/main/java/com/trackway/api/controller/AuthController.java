package com.trackway.api.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trackway.api.dto.LoginRequest;
import com.trackway.api.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
	
	@Autowired
	private CustomerService customerService;
	
	 @PostMapping("/login")
	    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
	        return customerService
	                .authenticate(request.username(), request.password())
	                .<ResponseEntity<?>>map(ResponseEntity::ok)
	                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                        .body(Map.of(
	                                "authenticated", false,
	                                "message", "Invalid username or password.")));
	    }

	    @PostMapping("/logout")
	    public ResponseEntity<Map<String, Boolean>> logout(
	            @RequestHeader(value = "Authorization", required = false) String authHeader) {
	    	customerService.revokeHeaderToken(authHeader);
	        return ResponseEntity.ok(Map.of("ok", true));
	    }

}
