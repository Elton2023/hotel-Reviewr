package com.hotelreviewer.hotel.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotelreviewer.hotel.entity.Hotel;
import com.hotelreviewer.hotel.service.HotelService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

	private final HotelService hotelService;

	@PostMapping
	public ResponseEntity<Hotel> create(@Valid @RequestBody Hotel hotel) {
		return ResponseEntity.status(HttpStatus.CREATED).body(hotelService.create(hotel));
	}

	@GetMapping
	public List<Hotel> getAll() {
		return hotelService.getAll();
	}

	@GetMapping("/{id}")
	public Hotel get(@PathVariable String id) {
		return hotelService.get(id);
	}
}
