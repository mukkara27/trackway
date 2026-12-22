package com.trackway.api.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.trackway.api.entity.Device;
import com.trackway.api.entity.DeviceRepository;

@Service
public class DeviceService {
	
	private final DeviceRepository deviceRepository;
	
	public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }
	
	public List<Device> getCustomerDevices(Long customerId){
		System.out.println("Here2 " + customerId);
		return this.deviceRepository.findByCustomerId(customerId);
	}

}
