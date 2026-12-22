package com.trackway.api.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.trackway.api.dto.LoginResponse;
import com.trackway.api.entity.Customer;
import com.trackway.api.entity.CustomerRepository;

@Service
public class CustomerService {
	
	private final CustomerRepository customerRepository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	 private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();
	 private final Algorithm algorithm = Algorithm.HMAC256("MYPASS123");
	
	public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository=customerRepository;
    }
	
	
	public Customer saveCustomer(Customer customer) {
		customer.setPassword(passwordEncoder.encode(customer.getPassword()));
		Customer savedCustomer = customerRepository.saveAndFlush(customer);
		return savedCustomer;
	}
	
	
	 public Optional<LoginResponse> authenticate(String username, String rawPassword) {
	        if (username == null || rawPassword == null) {
	            return Optional.empty();
	        }
	        
	        Customer customer =  customerRepository.customerByEmail(username);
	        if (customer == null || !passwordEncoder.matches(rawPassword, customer.getPassword())) {
	            return Optional.empty();
	        }

	        Instant expiresAt = Instant.now().plusSeconds(7200);
	        String token = createSignedToken(customer.getEmail(), customer.getRole(), 7200);
	        return Optional.of(new LoginResponse(true, token, customer.getEmail(), customer.getRole(), expiresAt.toString()));
	    }
	 
	 public boolean verifyToken(String token) {
		 
		    System.out.println(token);
	        if (token == null || token.isBlank() || revokedTokens.contains(token)) {
	            return false;
	        }
	        return true;
			/*
			 * String[] parts = token.split("\\."); if (parts.length != 2) { return false; }
			 * try {
			 * 
			 * String payload = new String(Base64.getUrlDecoder().decode(parts[0]),
			 * StandardCharsets.UTF_8); long expEpoch =
			 * Long.parseLong(payload.split("\\|")[2]); return
			 * Instant.now().getEpochSecond() < expEpoch; } catch (Exception ex) { return
			 * false; }
			 */
	    }

	    public void revokeHeaderToken(String authHeader) {
	        if (authHeader != null && authHeader.startsWith("Bearer ")) {
	            revokedTokens.add(authHeader.substring(7));
	        }
	    }

	    private String createSignedToken(String username, String role, long expiresAt) {
			
	        
	        return JWT.create()
	                .withIssuer("trackway-app")
	                .withSubject(username)
	                .withClaim("role", role)
	                .withIssuedAt(Instant.now())
	                .withExpiresAt(Instant.now().plusSeconds(expiresAt)) // Expires in 1 hour
	                .sign(algorithm);
	    }


	 
	

}
