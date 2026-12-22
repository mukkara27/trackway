package com.trackway.api.controller;


import java.io.IOException;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.trackway.api.service.CustomerService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration()
@EnableWebSecurity
public class SecurityConfig {

	
	 @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomerService customerService) throws Exception {
		 
		 OncePerRequestFilter bearerFilter = new OncePerRequestFilter() {
			 
			   
	            @Override
	            protected void doFilterInternal(
	                    HttpServletRequest request,
	                    HttpServletResponse response,
	                    FilterChain filterChain) throws ServletException, IOException {
	            	 System.out.println("AUTHENTICATING TOKEN");
	                String header = request.getHeader("Authorization");
	                if (header != null && header.startsWith("Bearer ")) {
	                	
	                	 System.out.println("HEADER IS NOT NULL");
	                    String token = header.substring(7);
	                    if (customerService.verifyToken(token)) {
	                    	 System.out.println("TOKEN VALIDATED");
	                        var auth = new UsernamePasswordAuthenticationToken("authenticated-user", null, List.of());
	                        SecurityContextHolder.getContext().setAuthentication(auth);
	                    } else {
	                    	 System.out.println("INVALID TOKEN");
	                        response.setStatus(HttpStatus.UNAUTHORIZED.value());
	                        return;
	                    }
	                }
	                filterChain.doFilter(request, response);
	            }
	        };
		 
        http
	            .authorizeHttpRequests(auth -> auth
	                // Allow unauthenticated access to public paths
	                .requestMatchers("/", "/error", "/api/public/**", "/api/v1/**").permitAll()
	                // Require authentication for all other endpoints
	                .anyRequest().authenticated()
	            ).cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
	            // Enable Google OAuth2 login
	            //.oauth2Login(oauth2 -> oauth2
	            //    .defaultSuccessUrl("http://localhost:4200", true)
	            //    .failureUrl("/error?error=true")
	            //)
	            .addFilterBefore(bearerFilter, UsernamePasswordAuthenticationFilter.class)
	            // Optional: Configure logout behavior
	            .logout(logout -> logout
	                .logoutSuccessUrl("http://localhost:4200")
	                .invalidateHttpSession(true)
	                .clearAuthentication(true)
	                .deleteCookies("JSESSIONID")
	            );

	        return http.build();
	    }
	 
	 @Bean
	    public CorsConfigurationSource corsConfigurationSource() {
	        CorsConfiguration configuration = new CorsConfiguration();
	        configuration.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:4200")); // Your frontend URL
	        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	        configuration.setAllowedHeaders(List.of("*"));
	        configuration.setAllowCredentials(true);

	        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	        source.registerCorsConfiguration("/**", configuration);
	        return source;
	    }
}
