package com.hotelreviewer.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.hotelreviewer.user.payload.Hotel;

/** Calls HOTEL-SERVICE, located through Eureka. */
@FeignClient(name = "HOTEL-SERVICE")
public interface HotelClient {

	@GetMapping("/hotels/{id}")
	Hotel getHotel(@PathVariable("id") String id);
}
