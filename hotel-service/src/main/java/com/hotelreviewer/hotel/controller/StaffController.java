package com.hotelreviewer.hotel.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demo endpoint used to show the gateway routing more than one path to the same service. */
@RestController
@RequestMapping("/staff")
public class StaffController {

	@GetMapping
	public List<String> getStaff() {
		return List.of("Josinho", "Siddesh", "Veena", "Hubert");
	}
}
