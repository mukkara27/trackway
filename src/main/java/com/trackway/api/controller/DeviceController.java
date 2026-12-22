package com.trackway.api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trackway.api.entity.Device;
import com.trackway.api.service.DeviceService;

@RestController
@RequestMapping(path="/api")
public class DeviceController {

	@Autowired
	private DeviceService deviceService;
	
	@GetMapping(path="/devices/{userid}", produces="application/json", headers="Accept=Application/json")
	public ResponseEntity<List<Device>> getCustomerDevice(@RequestHeader Map<String, String> headers, @PathVariable Long userid) {
		System.out.println("GETTING DEVICES");
		System.out.println("HEADER VALUE ###########:"+headers.get("Access-Control-Allow-Origin"));
		List<Device> devices = deviceService.getCustomerDevices(userid);
		return new ResponseEntity<List<Device>>(devices, HttpStatus.OK);
	}

}
