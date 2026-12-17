package com.hotelreviewer.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotelreviewer.hotel.entity.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, String> {
}
