package com.example.demo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class BusBookingService {
	private static final int SEAT_COUNT = 40;
	private final List<TripSchedule> schedules = List.of(
			new TripSchedule("ch-blr-01", "GreenLine Travels", "Chennai", "Bengaluru",
					LocalTime.of(21, 0), LocalTime.of(5, 30), new BigDecimal("850.00"), "AC Sleeper"),
			new TripSchedule("ch-cbe-01", "Kongu Express", "Chennai", "Coimbatore",
					LocalTime.of(22, 15), LocalTime.of(6, 15), new BigDecimal("720.00"), "AC Seater"),
			new TripSchedule("md-ch-01", "Pandian Travels", "Madurai", "Chennai",
					LocalTime.of(20, 30), LocalTime.of(5, 45), new BigDecimal("680.00"), "Non-AC Sleeper"),
			new TripSchedule("cbe-blr-01", "SRS Travels", "Coimbatore", "Bengaluru",
					LocalTime.of(22, 0), LocalTime.of(5, 0), new BigDecimal("790.00"), "AC Sleeper"));
	private final Map<String, Set<Integer>> bookedSeats = new ConcurrentHashMap<>();

	public List<String> cities() {
		return schedules.stream()
				.flatMap(schedule -> java.util.stream.Stream.of(schedule.from(), schedule.to()))
				.distinct()
				.sorted()
				.toList();
	}

	public List<BusTrip> searchTrips(String from, String to, LocalDate travelDate) {
		return schedules.stream()
				.filter(schedule -> schedule.from().equalsIgnoreCase(from)
						&& schedule.to().equalsIgnoreCase(to))
				.map(schedule -> toBusTrip(schedule, travelDate))
				.toList();
	}

	public BusTrip findTrip(String tripId, LocalDate travelDate) {
		return schedules.stream()
				.filter(schedule -> schedule.id().equals(tripId))
				.findFirst()
				.map(schedule -> toBusTrip(schedule, travelDate))
				.orElseThrow(() -> new IllegalArgumentException("The selected bus was not found."));
	}

	public synchronized Booking book(String tripId, String passengerName, String phone, int seatNumber,
			LocalDate travelDate) {
		TripSchedule schedule = schedules.stream()
				.filter(candidate -> candidate.id().equals(tripId))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("The selected bus was not found."));
		if (seatNumber < 1 || seatNumber > SEAT_COUNT) {
			throw new IllegalArgumentException("Choose a valid seat.");
		}

		String scheduleKey = scheduleKey(tripId, travelDate);
		Set<Integer> seats = bookedSeats.computeIfAbsent(scheduleKey, ignored -> ConcurrentHashMap.newKeySet());
		if (!seats.add(seatNumber)) {
			throw new IllegalArgumentException("That seat has just been booked. Please choose another seat.");
		}
		BusTrip trip = toBusTrip(schedule, travelDate);
		return new Booking(UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
				passengerName.trim(), phone.trim(), seatNumber, travelDate, trip);
	}

	private BusTrip toBusTrip(TripSchedule schedule, LocalDate travelDate) {
		Set<Integer> booked = bookedSeats.getOrDefault(scheduleKey(schedule.id(), travelDate), Set.of());
		List<Integer> availableSeats = new ArrayList<>();
		for (int seat = 1; seat <= SEAT_COUNT; seat++) {
			if (!booked.contains(seat)) {
				availableSeats.add(seat);
			}
		}
		return new BusTrip(schedule.id(), schedule.operator(), schedule.from(), schedule.to(),
				schedule.departure(), schedule.arrival(), schedule.fare(), schedule.busType(), availableSeats);
	}

	private String scheduleKey(String tripId, LocalDate travelDate) {
		return tripId + ":" + travelDate;
	}

	private record TripSchedule(String id, String operator, String from, String to,
			LocalTime departure, LocalTime arrival, BigDecimal fare, String busType) {
	}
}
