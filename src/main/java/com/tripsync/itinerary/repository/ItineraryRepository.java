package com.tripsync.itinerary.repository;

import com.tripsync.itinerary.entity.Itinerary;
import com.tripsync.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItineraryRepository extends JpaRepository<Itinerary,Long> {

    List<Itinerary> findByTripIdOrderByItineraryDateAsc(Long tripId);

    Optional<Itinerary> findByTripIdAndItineraryDate(Long tripId, LocalDate itineraryDate);

    Optional<Itinerary> findByTripIdAndId(Long tripId, Long id);

    boolean existsByTripIdAndItineraryDate(Long tripId, LocalDate itineraryDate);

    boolean existsByTripIdAndItineraryDateAndIdNot(Long tripId, LocalDate itineraryDate, Long id);

    List<Itinerary> trip(Trip trip);
}
