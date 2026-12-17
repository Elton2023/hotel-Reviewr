package com.hotelreviewer.user.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hotelreviewer.user.entity.User;
import com.hotelreviewer.user.exception.ResourceNotFoundException;
import com.hotelreviewer.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final RatingAggregator ratingAggregator;

	public User create(User user) {
		user.setId(UUID.randomUUID().toString());
		return userRepository.save(user);
	}

	public List<User> getAll() {
		return userRepository.findAll();
	}

	/** Returns the user together with their ratings and the rated hotels. */
	public User get(String userId) {
		User user = findUser(userId);
		user.setRatings(ratingAggregator.ratingsWithHotels(userId));
		return user;
	}

	public User update(String userId, User changes) {
		User user = findUser(userId);
		user.setName(changes.getName());
		user.setEmail(changes.getEmail());
		user.setAbout(changes.getAbout());
		return userRepository.save(user);
	}

	public void delete(String userId) {
		userRepository.delete(findUser(userId));
	}

	private User findUser(String userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
	}
}
