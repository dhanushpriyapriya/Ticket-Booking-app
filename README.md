# Wayfarer Bus Booking

A Spring Boot and Thymeleaf bus-ticket booking demo.

## Run

Requires Java 17. From this folder, run:

```powershell
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) in a browser.

## Features

- Search sample buses by route and travel date.
- View bus operator, departure and arrival times, bus type, fare, and available seats.
- Book a seat with passenger name and phone number.
- Show a ticket confirmation with ticket number and booking details.
- Prevent duplicate seat bookings for the same bus and date.

Bookings are stored in memory and are cleared when the application restarts. Routes and fares are demo data; no payment is processed.

Run tests with `.\mvnw.cmd test`.
