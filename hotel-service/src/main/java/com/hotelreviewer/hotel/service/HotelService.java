package com.hotelreviewer.hotel.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hotelreviewer.hotel.entity.Hotel;
import com.hotelreviewer.hotel.exception.ResourceNotFoundException;
import com.hotelreviewer.hotel.repository.HotelRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HotelService {

	private final HotelRepository hotelRepository;

	public Hotel create(Hotel hotel) {
		hotel.setId(UUID.randomUUID().toString());
		return hotelRepository.save(hotel);
	}

	public List<Hotel> getAll() {
		return hotelRepository.findAll();
	}

	public Hotel get(String id) {
		return hotelRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
	}
}
