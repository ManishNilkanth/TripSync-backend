package com.tripsync.itinerary.service.serviceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.ActivityRequest;
import com.tripsync.itinerary.dto.ActivityResponse;
import com.tripsync.itinerary.dto.UpdateActivityRequest;
import com.tripsync.itinerary.entity.Activity;
import com.tripsync.itinerary.entity.Itinerary;
import com.tripsync.itinerary.repository.ActivityRepository;
import com.tripsync.itinerary.service.ActivityService;
import com.tripsync.trip.entity.Trip;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
    
    private final ActivityRepository activityRepository;
    private final ItineraryServiceUtils itineraryServiceUtils;

    @Override
    public ActivityResponse createActivity(Long tripId, Long itineraryId, String authenticatedEmail, ActivityRequest request){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        //gets itinerary by id associated with trip
        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(trip.getId(),itineraryId);

        itineraryServiceUtils.validateActivityTimes(request.startTime(),request.endTime());

        Activity activity = Activity.builder()
                .itinerary(itinerary)
                .title(request.title())
                .description(request.description())
                .location(request.location())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .estimatedCost(request.estimatedCost())
                .displayOrder(request.displayOrder())
                .build();

        Activity savedActivity = activityRepository.save(activity);
        return itineraryServiceUtils.toActivityResponse(savedActivity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityResponse> getTripActivities(Long tripId, Long itineraryId, String authenticatedEmail) {

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        //gets itinerary by id associated with trip
        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(tripId,itineraryId);

        List<Activity> activities =  activityRepository.findByItineraryIdOrderByDisplayOrderAsc(itinerary.getId());

        return activities.stream()
                .map(itineraryServiceUtils::toActivityResponse)
                .toList();
    }

    @Override
    public ActivityResponse updateActivity(Long tripId,
                                           Long itineraryId,
                                           Long activityId,
                                           String authenticatedEmail,
                                           UpdateActivityRequest request) {

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        //gets itinerary by id associated with trip
        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(trip.getId(),itineraryId);

        Activity activity = activityRepository.findByIdAndItineraryId(activityId,itineraryId)
                .orElseThrow(()->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"Activity not found"));

        itineraryServiceUtils.validateActivityTimes(request.startTime(),request.endTime());

        activity.setTitle(request.title());
        activity.setDescription(request.description());
        activity.setLocation(request.location());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        activity.setEstimatedCost(request.estimatedCost());
        activity.setDisplayOrder(request.displayOrder());

        return itineraryServiceUtils.toActivityResponse(activityRepository.save(activity));
    }

    @Override
    public ApiResponse deleteActivity(Long tripId, Long itineraryId,
                                      Long activityId, String authenticatedEmail){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        //gets itinerary by id associated with trip
        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(tripId,itineraryId);

        Activity activity = activityRepository.findByIdAndItineraryId(activityId,itinerary.getId())
                .orElseThrow(()->new BusinessException("Activity not found for itinerary Id : "+ itineraryId , HttpStatus.NOT_FOUND));
        activityRepository.delete(activity);

        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }

}
