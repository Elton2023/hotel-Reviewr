package com.hotelreviewer.rating.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotelreviewer.rating.entity.Rating;
import com.hotelreviewer.rating.service.RatingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {

	private final RatingService ratingService;

	@PostMapping
	public ResponseEntity<Rating> create(@Valid @RequestBody Rating rating) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.create(rating));
	}

	@GetMapping
	public List<Rating> getAll() {
		return ratingService.getAll();
	}

	@GetMapping("/{ratingId}")
	public Rating get(@PathVariable String ratingId) {
		return ratingService.get(ratingId);
	}

	@GetMapping("/users/{userId}")
	public List<Rating> getByUser(@PathVariable String userId) {
		return ratingService.getByUser(userId);
	}

	@GetMapping("/hotels/{hotelId}")
	public List<Rating> getByHotel(@PathVariable String hotelId) {
		return ratingService.getByHotel(hotelId);
	}

	@PutMapping("/{ratingId}")
	public Rating update(@PathVariable String ratingId, @RequestBody Rating rating) {
		return ratingService.update(ratingId, rating);
	}

	@DeleteMapping("/{ratingId}")
	public ResponseEntity<Void> delete(@PathVariable String ratingId) {
		ratingService.delete(ratingId);
		return ResponseEntity.noContent().build();
	}
}
