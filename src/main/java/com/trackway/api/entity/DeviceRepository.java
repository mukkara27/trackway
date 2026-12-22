package com.trackway.api.entity;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long>{
	
	public List<Device> findByCustomerId(Long customerId);
	
}
