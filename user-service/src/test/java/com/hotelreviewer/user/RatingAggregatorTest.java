package com.hotelreviewer.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigurationProperties;

import com.hotelreviewer.user.client.HotelClient;
import com.hotelreviewer.user.client.RatingClient;
import com.hotelreviewer.user.payload.Hotel;
import com.hotelreviewer.user.payload.Rating;
import com.hotelreviewer.user.service.RatingAggregator;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;

@ExtendWith(MockitoExtension.class)
class RatingAggregatorTest {

	@Mock
	private RatingClient ratingClient;
	@Mock
	private HotelClient hotelClient;

	private RatingAggregator aggregator;

	@BeforeEach
	void setUp() {
		Resilience4JCircuitBreakerFactory factory = new Resilience4JCircuitBreakerFactory(
				CircuitBreakerRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults(), null,
				new Resilience4JConfigurationProperties());
		aggregator = new RatingAggregator(ratingClient, hotelClient, factory);
	}

	@Test
	void addsHotelDetailsToEachRating() {
		when(ratingClient.getRatingsByUser("u1")).thenReturn(List.of(
				Rating.builder().ratingId("r1").userId("u1").hotelId("h1").rating(5).build()));
		when(hotelClient.getHotel("h1")).thenReturn(new Hotel("h1", "Sea View", "Goa", "Beach"));

		List<Rating> ratings = aggregator.ratingsWithHotels("u1");

		assertThat(ratings).hasSize(1);
		assertThat(ratings.get(0).getHotel().getName()).isEqualTo("Sea View");
	}

	@Test
	void fallsBackToEmptyListWhenRatingServiceIsDown() {
		when(ratingClient.getRatingsByUser("u1")).thenThrow(new RuntimeException("connection refused"));

		assertThat(aggregator.ratingsWithHotels("u1")).isEmpty();
	}
}
