package com.tripsync.itinerary.service.serviceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.itinerary.dto.*;
import com.tripsync.itinerary.entity.Itinerary;
import com.tripsync.itinerary.repository.ItineraryRepository;
import com.tripsync.itinerary.service.ItineraryService;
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
@Transactional
public class ItineraryServiceImpl implements ItineraryService {

    private final ItineraryRepository itineraryRepository;
    private final ItineraryServiceUtils itineraryServiceUtils;

    @Override
    public ItineraryResponse createItinerary(Long tripId, String authenticatedEmail, ItineraryRequest request){

        //checks User and Trip existence and User accessibility to Trip
        Trip savedTrip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        if (itineraryRepository.existsByTripIdAndItineraryDate(tripId,request.date())){
            throw new BusinessException("An itinerary already exists for this date", HttpStatus.CONFLICT);
        }

        Itinerary itinerary = Itinerary.builder()
                .trip(savedTrip)
                .itineraryDate(request.date())
                .notes(request.note())
                .build();

        Itinerary saved = itineraryRepository.save(itinerary);
        return itineraryServiceUtils.toItineraryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItineraryResponse> getTripItineraries(Long tripId,String authenticatedEmail){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        return itineraryRepository.findByTripIdOrderByItineraryDateAsc(trip.getId())
                .stream()
                .map(itineraryServiceUtils::toItineraryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ItineraryResponse getItineraryById(Long tripId,Long itineraryId,String authenticatedEmail){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(trip.getId(), itineraryId);

        return itineraryServiceUtils.toItineraryResponse(itinerary);
    }

    @Override
    public ItineraryResponse updateItinerary(Long tripId, Long itineraryId, String authenticatedEmail, UpdateItineraryRequest request){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(trip.getId(), itineraryId);

        if (itineraryRepository.existsByTripIdAndItineraryDateAndIdNot(trip.getId(),request.date(),itineraryId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"An itinerary already exists for this date");
        }

        itinerary.setItineraryDate(request.date());
        itinerary.setNotes(request.note());
        Itinerary savedItinerary = itineraryRepository.save(itinerary);

        return itineraryServiceUtils.toItineraryResponse(savedItinerary);
    }

    @Override
    public ApiResponse deleteItinerary(Long tripId, Long itineraryId, String authenticatedEmail){

        //checks User and Trip existence and User accessibility to Trip
        Trip trip = itineraryServiceUtils.requireCanPerformAction(tripId, authenticatedEmail);

        Itinerary itinerary = itineraryServiceUtils.getItineraryForTrip(trip.getId(), itineraryId);

        itineraryRepository.delete(itinerary);

        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }


}