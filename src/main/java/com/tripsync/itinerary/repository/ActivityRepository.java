package com.tripsync.itinerary.repository;

import com.tripsync.itinerary.entity.Activity;
import com.tripsync.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@ResponseBody
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByItineraryIdOrderByDisplayOrderAsc(Long itineraryId);

    List<Activity> findByItineraryTripIdOrderByDisplayOrderAsc(Long itineraryTripId);
}
