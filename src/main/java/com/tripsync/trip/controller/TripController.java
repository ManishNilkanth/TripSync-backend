package com.tripsync.trip.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.*;
import com.tripsync.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips")
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(@Valid @RequestBody TripRequest request){

        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        TripResponse response = tripService.createTrip(currentUserEmail,request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TripResponse>> getMyTrips(){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        return ResponseEntity.ok(tripService.getMyTrips(currentUserEmail));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long tripId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        return ResponseEntity.ok(tripService.getTripById(tripId,currentUserEmail));
    }

    @PutMapping("/{tripId}")
    public ResponseEntity<TripResponse> updateTrip(@PathVariable Long tripId, @Valid @RequestBody UpdateTripRequest request){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        return ResponseEntity.ok(tripService.updateTrip(tripId,currentUserEmail,request));
    }

    @DeleteMapping("/{tripId}")
    public ResponseEntity<ApiResponse> deleteTrip(@PathVariable Long tripId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        tripService.deleteTrip(tripId,currentUserEmail);
        return ResponseEntity.noContent().build();
    }
}