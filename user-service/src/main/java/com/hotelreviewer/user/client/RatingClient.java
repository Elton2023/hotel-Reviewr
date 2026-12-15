package com.hotelreviewer.user.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.hotelreviewer.user.payload.Rating;

/** Calls RATING-SERVICE, located through Eureka. */
@FeignClient(name = "RATING-SERVICE")
public interface RatingClient {

	@GetMapping("/ratings/users/{userId}")
	List<Rating> getRatingsByUser(@PathVariable("userId") String userId);
}
