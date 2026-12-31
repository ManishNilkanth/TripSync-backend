package com.tripsync.itinerary.service;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.ItineraryRequest;
import com.tripsync.itinerary.dto.ItineraryResponse;
import com.tripsync.itinerary.dto.UpdateItineraryRequest;
import com.tripsync.user.entity.User;

import java.util.List;

public interface ItineraryService {

    ItineraryResponse createItinerary(Long tripId, String authenticatedEmail, ItineraryRequest request);

    List<ItineraryResponse> getTripItineraries(Long tripId, String authenticatedEmail);

    ItineraryResponse getItineraryById(Long tripId,Long itineraryId,String authenticatedEmail);

    ItineraryResponse updateItinerary(Long tripId, Long itineraryId, String authenticatedEmail, UpdateItineraryRequest request);

    ApiResponse deleteItinerary(Long tripId, Long itineraryId, String authenticatedEmail);
}

