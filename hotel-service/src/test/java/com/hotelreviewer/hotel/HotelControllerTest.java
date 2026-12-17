package com.hotelreviewer.hotel;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.hotelreviewer.hotel.controller.HotelController;
import com.hotelreviewer.hotel.entity.Hotel;
import com.hotelreviewer.hotel.exception.ResourceNotFoundException;
import com.hotelreviewer.hotel.service.HotelService;

@WebMvcTest(HotelController.class)
class HotelControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private HotelService hotelService;

	@Test
	void create_returns201() throws Exception {
		when(hotelService.create(any(Hotel.class))).thenReturn(new Hotel("h1", "Sea View", "Goa", "Beach"));

		mockMvc.perform(post("/hotels").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Sea View\",\"location\":\"Goa\",\"about\":\"Beach\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("h1"));
	}

	@Test
	void create_missingName_returns400() throws Exception {
		mockMvc.perform(post("/hotels").contentType(MediaType.APPLICATION_JSON)
				.content("{\"location\":\"Goa\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void get_unknown_returns404() throws Exception {
		when(hotelService.get("nope")).thenThrow(new ResourceNotFoundException("Hotel not found with id: nope"));

		mockMvc.perform(get("/hotels/nope"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.success").value(false));
	}
}
