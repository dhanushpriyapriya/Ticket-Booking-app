package com.example.demo;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void homePageRendersSearchForm() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(view().name("index"))
				.andExpect(content().string(containsString("PLAN YOUR JOURNEY")));
	}

	@Test
	void tripSearchRendersMatchingBus() throws Exception {
		mockMvc.perform(get("/trips")
				.param("from", "Chennai")
				.param("to", "Bengaluru")
				.param("travelDate", LocalDate.now().plusDays(1).toString()))
				.andExpect(status().isOk())
				.andExpect(view().name("trips"))
				.andExpect(content().string(containsString("GreenLine Travels")));
	}

	@Test
	void bookingShowsConfirmedTicket() throws Exception {
		mockMvc.perform(post("/book")
				.param("tripId", "ch-blr-01")
				.param("travelDate", LocalDate.now().plusDays(2).toString())
				.param("passengerName", "Test Passenger")
				.param("phone", "9876543210")
				.param("seatNumber", "40"))
				.andExpect(status().isOk())
				.andExpect(view().name("ticket"))
				.andExpect(content().string(containsString("BOOKING CONFIRMED")))
				.andExpect(content().string(containsString("Test Passenger")));
	}
}
