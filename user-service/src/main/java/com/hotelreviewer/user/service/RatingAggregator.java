package com.hotelreviewer.user.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

import com.hotelreviewer.user.client.HotelClient;
import com.hotelreviewer.user.client.RatingClient;
import com.hotelreviewer.user.payload.Rating;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Fetches a user's ratings from RATING-SERVICE and adds hotel details from HOTEL-SERVICE.
 * Wrapped in a Resilience4j circuit breaker: if either service is down, the user is still
 * returned, just without ratings, instead of the whole request failing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RatingAggregator {

	static final String BREAKER = "ratingHotelBreaker";

	private final RatingClient ratingClient;
	private final HotelClient hotelClient;
	private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

	public List<Rating> ratingsWithHotels(String userId) {
		return circuitBreakerFactory.create(BREAKER).run(
				() -> ratingClient.getRatingsByUser(userId).stream()
						.peek(rating -> rating.setHotel(hotelClient.getHotel(rating.getHotelId())))
						.collect(Collectors.toList()),
				error -> {
					log.warn("Could not load ratings for user {}: {}", userId, error.toString());
					return Collections.emptyList();
				});
	}
}
