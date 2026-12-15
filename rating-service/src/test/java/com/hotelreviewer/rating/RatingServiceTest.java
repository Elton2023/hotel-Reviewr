package com.hotelreviewer.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hotelreviewer.rating.entity.Rating;
import com.hotelreviewer.rating.exception.ResourceNotFoundException;
import com.hotelreviewer.rating.repository.RatingRepository;
import com.hotelreviewer.rating.service.RatingService;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

	@Mock
	private RatingRepository ratingRepository;
	@InjectMocks
	private RatingService ratingService;

	@Test
	void update_changesScoreAndFeedbackOnly() {
		Rating existing = Rating.builder().ratingId("r1").userId("u1").hotelId("h1").rating(2).feedback("meh").build();
		when(ratingRepository.findById("r1")).thenReturn(Optional.of(existing));
		when(ratingRepository.save(existing)).thenReturn(existing);

		Rating updated = ratingService.update("r1", Rating.builder().userId("other").rating(5).feedback("great").build());

		assertThat(updated.getRating()).isEqualTo(5);
		assertThat(updated.getFeedback()).isEqualTo("great");
		assertThat(updated.getUserId()).isEqualTo("u1");
	}

	@Test
	void get_unknown_throwsNotFound() {
		when(ratingRepository.findById("nope")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> ratingService.get("nope")).isInstanceOf(ResourceNotFoundException.class);
	}
}
