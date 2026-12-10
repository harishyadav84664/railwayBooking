package com.railway.web.dto;

import com.railway.domain.Booking;
import com.railway.domain.Train;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Request / response shapes of the REST API. */
public final class Dtos {

    private Dtos() {
    }

    // ---------------------------------------------------------------- requests

    public record RegisterRequest(
            @NotBlank(message = "Username is required.")
            @Size(min = 3, max = 50, message = "Username must have 3 to 50 characters.") String username,
            @NotBlank(message = "Password is required.")
            @Size(min = 6, max = 72, message = "Password must have 6 to 72 characters.") String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Username is required.") String username,
            @NotBlank(message = "Password is required.") String password) {
    }

    public record BookingRequest(
            @NotBlank(message = "Passenger name is required.")
            @Size(max = 100, message = "Passenger name is too long.") String passengerName,
            @NotNull(message = "Train number is required.") Integer trainNumber,
            @NotNull(message = "Number of seats is required.")
            @Min(value = 1, message = "Book at least 1 seat.")
            @Max(value = 100, message = "Too many seats in one booking.") Integer seats) {
    }

    public record TrainRequest(
            @NotNull(message = "Train number is required.")
            @Min(value = 1, message = "Train number must be positive.") Integer trainNumber,
            @NotBlank(message = "Train name is required.")
            @Size(max = 100, message = "Train name is too long.") String trainName,
            @NotBlank(message = "Source is required.")
            @Size(max = 80, message = "Source is too long.") String source,
            @NotBlank(message = "Destination is required.")
            @Size(max = 80, message = "Destination is too long.") String destination,
            @NotNull(message = "Total seats is required.")
            @Min(value = 1, message = "Total seats must be positive.") Integer totalSeats,
            @NotNull(message = "Fare is required.")
            @DecimalMin(value = "0.01", message = "Fare must be positive.") BigDecimal fare) {
    }

    // --------------------------------------------------------------- responses

    public record LoginResponse(String token, String username, String role) {
    }

    public record MeResponse(String username, String role) {
    }

    public record TrainResponse(int trainNumber, String trainName, String source, String destination,
                                int totalSeats, int availableSeats, BigDecimal fare) {
        public static TrainResponse of(Train t) {
            return new TrainResponse(t.getTrainNumber(), t.getTrainName(), t.getSource(), t.getDestination(),
                    t.getTotalSeats(), t.getAvailableSeats(), t.getFare());
        }
    }

    public record BookingResponse(long pnr, String username, String passengerName, int trainNumber,
                                  String trainName, int seats, BigDecimal totalFare, String status,
                                  LocalDateTime bookedAt) {
        public static BookingResponse of(Booking b) {
            return new BookingResponse(b.getPnr(), b.getUsername(), b.getPassengerName(),
                    b.getTrain().getTrainNumber(), b.getTrain().getTrainName(), b.getSeats(),
                    b.getTotalFare(), b.getStatus(), b.getBookedAt());
        }
    }

    public record ReportResponse(long users, long trains, long bookings, long confirmedBookings) {
    }
}
