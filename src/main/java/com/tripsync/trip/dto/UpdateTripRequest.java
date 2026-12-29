package com.tripsync.trip.dto;

import com.tripsync.trip.entity.TripStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateTripRequest(
        @NotBlank(message = "Trip title is required")
        @Size(max = 150)
        String  title,

        @NotBlank(message = "destination is required")
        @Size(max = 200)
        String destination,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotNull(message = "budget is required")
        BigDecimal budget,

        @NotNull(message = "status is required")
        TripStatus status
) {
}
