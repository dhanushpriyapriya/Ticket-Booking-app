package com.example.demo;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BusBookingController {
	private final BusBookingService bookingService;

	public BusBookingController(BusBookingService bookingService) {
		this.bookingService = bookingService;
	}

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("cities", bookingService.cities());
		model.addAttribute("travelDate", LocalDate.now().plusDays(1));
		return "index";
	}

	@GetMapping("/trips")
	public String trips(@RequestParam String from, @RequestParam String to,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate, Model model) {
		model.addAttribute("from", from);
		model.addAttribute("to", to);
		model.addAttribute("travelDate", travelDate);
		model.addAttribute("trips", bookingService.searchTrips(from, to, travelDate));
		return "trips";
	}

	@GetMapping("/book")
	public String bookingForm(@RequestParam String tripId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate, Model model) {
		model.addAttribute("trip", bookingService.findTrip(tripId, travelDate));
		model.addAttribute("travelDate", travelDate);
		model.addAttribute("error", null);
		return "booking";
	}

	@PostMapping("/book")
	public String book(@RequestParam String tripId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate,
			@RequestParam String passengerName, @RequestParam String phone, @RequestParam int seatNumber,
			Model model) {
		if (passengerName.isBlank() || !phone.matches("[0-9+() -]{8,20}") || travelDate.isBefore(LocalDate.now())) {
			return showBookingError(tripId, travelDate, "Enter a passenger name, a valid phone number, and a valid travel date.", model);
		}
		try {
			model.addAttribute("booking", bookingService.book(tripId, passengerName, phone, seatNumber, travelDate));
			return "ticket";
		} catch (IllegalArgumentException exception) {
			return showBookingError(tripId, travelDate, exception.getMessage(), model);
		}
	}

	private String showBookingError(String tripId, LocalDate travelDate, String error, Model model) {
		model.addAttribute("trip", bookingService.findTrip(tripId, travelDate));
		model.addAttribute("travelDate", travelDate);
		model.addAttribute("error", error);
		return "booking";
	}
}
