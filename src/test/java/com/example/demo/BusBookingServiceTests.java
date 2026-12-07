package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BusBookingServiceTests {
	private final BusBookingService bookingService = new BusBookingService();

	@Test
	void bookingReservesSeatAndRejectsDuplicateForSameTripAndDate() {
		LocalDate travelDate = LocalDate.now().plusDays(1);

		Booking booking = bookingService.book("ch-blr-01", "Arun Kumar", "9876543210", 4, travelDate);

		assertEquals(4, booking.seatNumber());
		assertEquals(39, bookingService.findTrip("ch-blr-01", travelDate).availableSeats().size());
		assertThrows(IllegalArgumentException.class,
				() -> bookingService.book("ch-blr-01", "Meena", "9876543211", 4, travelDate));
	}

	@Test
	void seatReservationIsIndependentForAnotherTravelDate() {
		LocalDate firstDate = LocalDate.now().plusDays(1);
		LocalDate secondDate = firstDate.plusDays(1);

		bookingService.book("ch-blr-01", "Arun Kumar", "9876543210", 4, firstDate);

		assertEquals(40, bookingService.findTrip("ch-blr-01", secondDate).availableSeats().size());
	}
}
