package com.trackway.api.entity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocationRepository extends JpaRepository<Location, Long>{

	public List<Location> findByDeviceId(Long devciceId);
	
	
	@Query(value="SELECT * FROM trackway.location WHERE device_id = :deviceId order by recorded_date_time desc LIMIT 1",  nativeQuery = true)
	public Location latestLoaction(@Param("deviceId") Long deviceId);
}
