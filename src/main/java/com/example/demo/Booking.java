package com.example.demo;

import java.time.LocalDate;

public record Booking(
		String ticketNumber,
		String passengerName,
		String phone,
		int seatNumber,
		LocalDate travelDate,
		BusTrip trip) {
}
