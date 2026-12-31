package com.tripsync.itinerary.service;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.ActivityRequest;
import com.tripsync.itinerary.dto.ActivityResponse;
import com.tripsync.itinerary.dto.UpdateActivityRequest;
import com.tripsync.user.entity.User;

import java.util.List;

public interface ActivityService {
    ActivityResponse createActivity(Long tripId, Long itineraryId, String authenticatedEmail, ActivityRequest request);

    List<ActivityResponse> getTripActivities(Long tripId, Long itineraryId, String authenticatedEmail);

    ActivityResponse updateActivity(Long tripId,Long itineraryId, Long activityId,String authenticatedEmail, UpdateActivityRequest request);

    ApiResponse deleteActivity(Long tripId, Long itineraryId, Long activityId, String authenticatedEmail);

}
