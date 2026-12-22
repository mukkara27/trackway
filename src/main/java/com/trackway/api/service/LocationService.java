package com.trackway.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.trackway.api.entity.Location;
import com.trackway.api.entity.LocationRepository;

@Service
public class LocationService {
	
	private final LocationRepository locationRepository;
	
	public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }
	
	public List<Location> getLocations(Long deviceId){
		System.out.println("DeviceId " + deviceId);
		return this.locationRepository.findByDeviceId(deviceId);
	}
	
	public Location getLatestLocations(Long deviceId){
		System.out.println("DeviceId " + deviceId);
		return this.locationRepository.latestLoaction(deviceId);
	}
	

}
