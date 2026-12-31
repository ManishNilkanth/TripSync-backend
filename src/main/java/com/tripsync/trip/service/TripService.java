package com.tripsync.trip.service;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.*;

import java.util.List;

public interface TripService {

    TripResponse createTrip(String authenticatedEmail, TripRequest request);

    List<TripResponse> getMyTrips(String authenticatedEmail);

    TripResponse getTripById(Long tripId, String authenticatedEmail);

    TripResponse updateTrip(Long tripId, String authenticatedEmail, UpdateTripRequest request);

    ApiResponse deleteTrip(Long tripId, String authenticatedEmail);
}
