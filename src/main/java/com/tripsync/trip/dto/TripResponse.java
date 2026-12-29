package com.tripsync.trip.dto;

import com.tripsync.trip.entity.TripStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripResponse(
        Long id,
        String title,
        String destination,
        String description,
        BigDecimal budget,
        TripStatus status,
        LocalDate statDate,
        LocalDate endDate,
        Long ownerId,
        String ownerName

) {
}
