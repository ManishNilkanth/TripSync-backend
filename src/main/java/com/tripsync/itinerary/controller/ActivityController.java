package com.tripsync.itinerary.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.ActivityRequest;
import com.tripsync.itinerary.dto.ActivityResponse;
import com.tripsync.itinerary.dto.UpdateActivityRequest;
import com.tripsync.itinerary.service.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}/itineraries/{itineraryId}/activities")
public class ActivityController {

    private final ActivityService activityService;


    @PostMapping("/create")
    public ResponseEntity<ActivityResponse> createActivity(@PathVariable Long tripId, @PathVariable Long itineraryId,
                                         @Valid @RequestBody ActivityRequest request){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        ActivityResponse response =  activityService.createActivity(tripId,itineraryId, currentUserEmail,request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getActivities(@PathVariable Long tripId,
                                                @PathVariable Long itineraryId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        List<ActivityResponse> responses = activityService.getTripActivities(tripId,itineraryId,currentUserEmail);

        return  ResponseEntity.ok(responses);
    }

    @PutMapping("/{activityId}")
    public ResponseEntity<ActivityResponse> updateActivity(@PathVariable Long tripId,
                                           @PathVariable Long itineraryId,
                                           @PathVariable Long activityId,
                                           @Valid @RequestBody UpdateActivityRequest request){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        ActivityResponse response = activityService.updateActivity(tripId,itineraryId,activityId,currentUserEmail,request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{activityId}")
    public ResponseEntity<ApiResponse> deleteActivity(@PathVariable Long tripId,
                                      @PathVariable Long itineraryId,
                                      @PathVariable Long activityId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();
        ApiResponse response = activityService.deleteActivity(tripId,itineraryId,activityId,currentUserEmail);
        return ResponseEntity.ok(response);
    }
}
