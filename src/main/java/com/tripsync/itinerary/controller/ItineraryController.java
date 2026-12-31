package com.tripsync.itinerary.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.*;
import com.tripsync.itinerary.service.ItineraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}/itineraries")
public class ItineraryController {

    private final ItineraryService itineraryService;

    @PostMapping("/create")
    public ResponseEntity<ItineraryResponse> createItinerary(@PathVariable Long tripId, @Valid @RequestBody ItineraryRequest request){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        ItineraryResponse response = itineraryService.createItinerary(tripId,currentUserEmail,request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ItineraryResponse>> getItineraries(@PathVariable Long tripId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        List<ItineraryResponse> responses = itineraryService.getTripItineraries(tripId,currentUserEmail);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/{itineraryId}")
    public ResponseEntity<ItineraryResponse> getItinerary(@PathVariable Long tripId, @PathVariable Long itineraryId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        ItineraryResponse response =  itineraryService.getItineraryById(tripId,itineraryId,currentUserEmail);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{itineraryId}")
    public ResponseEntity<ItineraryResponse> updateItinerary(@PathVariable Long tripId,
                                                             @PathVariable Long itineraryId,
                                             @Valid @RequestBody UpdateItineraryRequest request)
    {
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        ItineraryResponse response = itineraryService.updateItinerary(tripId,itineraryId,currentUserEmail,request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{itineraryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<ApiResponse> deleteItinerary(@PathVariable Long tripId, @PathVariable Long itineraryId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        ApiResponse response = itineraryService.deleteItinerary(tripId,itineraryId, currentUserEmail);
        return ResponseEntity.ok(response);
    }

}
