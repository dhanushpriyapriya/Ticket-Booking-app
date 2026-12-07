package com.example.demo;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public record BusTrip(
		String id,
		String operator,
		String from,
		String to,
		LocalTime departure,
		LocalTime arrival,
		BigDecimal fare,
		String busType,
		List<Integer> availableSeats) {
}
