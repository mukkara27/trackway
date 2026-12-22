package com.trackway.api.controller;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.trackway.api.entity.Location;
import com.trackway.api.service.LocationService;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping(path="/api")
public class LocationController {
	

	
	@Autowired
	private LocationService locationService;
	
	@GetMapping(path="/locations", produces="application/json")
	public ResponseEntity<List<Location>> getDeviceLocations() {
		System.out.println("Getting locations");
		List<Location> locations = locationService.getLocations(1L);
		return new ResponseEntity<List<Location>>(locations, HttpStatus.OK);
		
	}
    
    
    @GetMapping(path = "/streamlocation", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamData() {
        // Keep connection open indefinitely (0L) or set a timeout in milliseconds
        SseEmitter emitter = new SseEmitter(0L);

        // Use a background thread to push updates
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                while (true) {
                  
                    Location data = locationService.getLatestLocations(1L);
                    emitter.send(SseEmitter.event().name("message").data(data));
                    Thread.sleep(20000); // Push every 2 seconds
                }
            } catch (IOException | InterruptedException e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

}
