package com.trackway.api.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LandingController {
	
	 @GetMapping("/landing")
	public String sayHello() {
		 return "HELLO, OAUTH IS SUCCESSFULL";
	}

	
	@GetMapping("/error")
	public String error() {
		 return "ERROR";
	}

}
