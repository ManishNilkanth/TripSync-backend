package com.tripsync.itinerary.service.serviceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.itinerary.dto.ActivityResponse;
import com.tripsync.itinerary.dto.ItineraryResponse;
import com.tripsync.itinerary.entity.Activity;
import com.tripsync.itinerary.entity.Itinerary;
import com.tripsync.itinerary.repository.ActivityRepository;
import com.tripsync.itinerary.repository.ItineraryRepository;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@RequiredArgsConstructor
@Component
public class ItineraryServiceUtils {

    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final ItineraryRepository itineraryRepository;
    
    public User getUser(String email){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(normalizedEmail).
                orElseThrow(()->
                        new BusinessException(
                                "Authenticated user not found with user email : " + normalizedEmail ,
                                HttpStatus.UNAUTHORIZED)
                );
    }

    public Trip getTrip(Long tripId){
        return tripRepository.findById(tripId).orElseThrow(()->
                new BusinessException("Trip not found with trip Id : " + tripId, HttpStatus.NOT_FOUND));
    }

    public Itinerary getItineraryForTrip(Long tripId, Long itineraryId) {
        Itinerary itinerary = itineraryRepository.findByTripIdAndId(tripId, itineraryId)
                .orElseThrow(()-> new BusinessException("Itinerary not found for trip id :" + tripId));

        return itinerary;
    }

    public Trip requireCanPerformAction(Long tripId,String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        
        if (checkUserAccessibilityToTrip(trip, user)){
            throw new BusinessException("you do not have permission to edit this trip." , HttpStatus.FORBIDDEN);
        }
        return trip;
    }

    public void requireTripAccess(Long tripId,String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        
        if (checkUserAccessibilityToTrip(trip, user)){
            throw new BusinessException("You do not have access to this trip" , HttpStatus.FORBIDDEN);
        }
    }

    public boolean checkUserAccessibilityToTrip(Trip trip,User user){
        if (trip.getOwner()!=null && trip.getOwner().getId().equals(user.getId())){
            return false;
        }
        return !tripMemberRepository.existsByTripIdAndUserId(trip.getId(), user.getId());
    }
    

    public void validateActivityTimes(java.time.LocalTime statTime, java.time.LocalTime endTime){
        if (!endTime.isAfter(statTime)){
            throw new BusinessException("Activity end time must be after start time", HttpStatus.BAD_REQUEST);
        }
    }
    
    
    public ItineraryResponse toItineraryResponse(Itinerary savedItinerary){
        List<ActivityResponse> activities = activityRepository.findByItineraryIdOrderByDisplayOrderAsc(savedItinerary.getId())
                .stream()
                .map(this::toActivityResponse)
                .toList();
        return new ItineraryResponse(
                savedItinerary.getId(),
                savedItinerary.getTrip().getId(),
                savedItinerary.getItineraryDate(),
                savedItinerary.getNotes(),
                activities
        );
    }
    
    
    public ActivityResponse toActivityResponse(Activity savedActivity){
        return new ActivityResponse(
                savedActivity.getId(),
                savedActivity.getTitle(),
                savedActivity.getDescription(),
                savedActivity.getLocation(),
                savedActivity.getStartTime(),
                savedActivity.getEndTime(),
                savedActivity.getEstimatedCost(),
                savedActivity.getDisplayOrder()
        );
    }
}
