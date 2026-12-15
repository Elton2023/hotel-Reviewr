package com.hotelreviewer.hotel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.hotelreviewer.hotel.entity.Hotel;
import com.hotelreviewer.hotel.exception.ResourceNotFoundException;
import com.hotelreviewer.hotel.repository.HotelRepository;
import com.hotelreviewer.hotel.service.HotelService;

/** Service + repository against an in-memory H2 database. */
@DataJpaTest
class HotelServiceTest {

	@Autowired
	private HotelRepository hotelRepository;

	private HotelService hotelService;

	@BeforeEach
	void setUp() {
		hotelService = new HotelService(hotelRepository);
	}

	@Test
	void create_assignsIdAndPersists() {
		Hotel saved = hotelService.create(new Hotel(null, "Sea View", "Goa", "Beach hotel"));

		assertThat(saved.getId()).isNotBlank();
		assertThat(hotelService.get(saved.getId()).getName()).isEqualTo("Sea View");
		assertThat(hotelService.getAll()).hasSize(1);
	}

	@Test
	void get_unknownId_throwsNotFound() {
		assertThatThrownBy(() -> hotelService.get("missing"))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("missing");
	}
}
