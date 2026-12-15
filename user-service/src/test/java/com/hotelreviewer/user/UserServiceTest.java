package com.hotelreviewer.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hotelreviewer.user.entity.User;
import com.hotelreviewer.user.exception.ResourceNotFoundException;
import com.hotelreviewer.user.payload.Rating;
import com.hotelreviewer.user.repository.UserRepository;
import com.hotelreviewer.user.service.RatingAggregator;
import com.hotelreviewer.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private RatingAggregator ratingAggregator;
	@InjectMocks
	private UserService userService;

	@Test
	void create_generatesId() {
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

		User created = userService.create(User.builder().name("Jane").email("jane@example.com").build());

		assertThat(created.getId()).isNotBlank();
	}

	@Test
	void get_includesRatings() {
		User user = User.builder().id("u1").name("Jane").build();
		when(userRepository.findById("u1")).thenReturn(Optional.of(user));
		when(ratingAggregator.ratingsWithHotels("u1")).thenReturn(List.of(Rating.builder().ratingId("r1").build()));

		assertThat(userService.get("u1").getRatings()).extracting(Rating::getRatingId).containsExactly("r1");
	}

	@Test
	void get_unknownUser_throwsNotFoundWithoutCallingOtherServices() {
		when(userRepository.findById("x")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.get("x")).isInstanceOf(ResourceNotFoundException.class);
		verify(ratingAggregator, never()).ratingsWithHotels(any());
	}

	@Test
	void update_changesOnlyEditableFields() {
		User existing = User.builder().id("u1").name("Old").email("old@example.com").build();
		when(userRepository.findById("u1")).thenReturn(Optional.of(existing));
		when(userRepository.save(existing)).thenReturn(existing);

		User updated = userService.update("u1", User.builder().id("hacked").name("New").email("new@example.com").build());

		assertThat(updated.getId()).isEqualTo("u1");
		assertThat(updated.getName()).isEqualTo("New");
	}
}
