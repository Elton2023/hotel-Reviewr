package com.hotelreviewer.rating.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hotelreviewer.rating.entity.Rating;
import com.hotelreviewer.rating.exception.ResourceNotFoundException;
import com.hotelreviewer.rating.repository.RatingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RatingService {

	private final RatingRepository ratingRepository;

	public Rating create(Rating rating) {
		rating.setRatingId(null);
		return ratingRepository.save(rating);
	}

	public List<Rating> getAll() {
		return ratingRepository.findAll();
	}

	public Rating get(String ratingId) {
		return ratingRepository.findById(ratingId)
				.orElseThrow(() -> new ResourceNotFoundException("Rating not found with id: " + ratingId));
	}

	public List<Rating> getByUser(String userId) {
		return ratingRepository.findByUserId(userId);
	}

	public List<Rating> getByHotel(String hotelId) {
		return ratingRepository.findByHotelId(hotelId);
	}

	public Rating update(String ratingId, Rating changes) {
		Rating rating = get(ratingId);
		rating.setRating(changes.getRating());
		rating.setFeedback(changes.getFeedback());
		return ratingRepository.save(rating);
	}

	public void delete(String ratingId) {
		ratingRepository.delete(get(ratingId));
	}
}
