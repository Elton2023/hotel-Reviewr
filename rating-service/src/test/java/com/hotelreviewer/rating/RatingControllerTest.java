package com.hotelreviewer.rating;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.hotelreviewer.rating.controller.RatingController;
import com.hotelreviewer.rating.entity.Rating;
import com.hotelreviewer.rating.service.RatingService;

@WebMvcTest(RatingController.class)
class RatingControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private RatingService ratingService;

	@Test
	void getByUser_returnsRatings() throws Exception {
		when(ratingService.getByUser("u1")).thenReturn(
				List.of(Rating.builder().ratingId("r1").userId("u1").hotelId("h1").rating(4).build()));

		mockMvc.perform(get("/ratings/users/u1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].rating").value(4));
	}

	@Test
	void create_scoreOutOfRange_returns400() throws Exception {
		mockMvc.perform(post("/ratings").contentType(MediaType.APPLICATION_JSON)
				.content("{\"userId\":\"u1\",\"hotelId\":\"h1\",\"rating\":9}"))
				.andExpect(status().isBadRequest());
	}
}
