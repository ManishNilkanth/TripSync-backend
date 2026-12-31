package com.tripsync.trip.service.serviceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.common.exceptions.UserNotFoundException;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.*;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.entity.TripMemberRole;
import com.tripsync.trip.entity.TripStatus;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.trip.service.TripService;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TripServiceImpl implements TripService {
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;

    @Override
    public TripResponse createTrip(String authenticatedEmail, TripRequest request){
       //validating dates
        validateDates(request.startDate(),request.endDate());

        //Fetching Current Login user
        User owner = getUserByEmail(authenticatedEmail);

        Trip trip = Trip.builder()
                .title(request.title())
                .description(request.description())
                .destination(request.destination())
                .budget(request.budget())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .owner(owner)
                .status(TripStatus.PLANNED)
                .build();
        Trip savedTrip = tripRepository.save(trip);

        //saving Trip member as owner of trip
        TripMember ownerMember = TripMember.builder()
                .trip(savedTrip)
                .user(owner)
                .role(TripMemberRole.OWNER)
                .joinedAt(LocalDateTime.now())
                .build();
        tripMemberRepository.save(ownerMember);

        return toTripResponse(savedTrip);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripResponse> getMyTrips(String authenticatedEmail){
        User user = getUserByEmail(authenticatedEmail);

        List<TripMember> memberships = tripMemberRepository.findByUserId(user.getId());

        return memberships.stream()
                .map(TripMember::getTrip)
                .distinct()
                .map(this::toTripResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponse getTripById(Long tripId, String authenticatedEmail){
        //fetch login user
        User user = getUserByEmail(authenticatedEmail);
        //fetch trip by tripId
        Trip trip = getTripByTripId(tripId);

        //The user should be member of this trip
        requireMembership(trip.getId(),user.getId());

        return toTripResponse(trip);
    }

    @Override
    public TripResponse updateTrip(Long tripId, String authenticatedEmail, UpdateTripRequest request){
        //validate dates
        validateDates(request.startDate(),request.endDate());

        //fetch login user
        User user = getUserByEmail(authenticatedEmail);

        //fetch trip by trip id
        Trip trip = getTripByTripId(tripId);

        //The user must be the owner of this trip for updating the trip
        requireOwnership(trip,user);

        //updating saved trip with updated data
        trip.setTitle(request.title().trim());
        trip.setDescription(request.description());
        trip.setDestination(request.destination());
        trip.setBudget(request.budget());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        trip.setStatus(request.status());

        return toTripResponse(tripRepository.save(trip));
    }

    @Override
    public ApiResponse deleteTrip(Long tripId, String authenticatedEmail){
        //fetch login user
        User user = getUserByEmail(authenticatedEmail);

        //fetch trip by trip id
        Trip trip = getTripByTripId(tripId);

        //user must be owner of this trip to delete the trip
        requireOwnership(trip,user);

        //deleting all associated members of trip . alternative can apply cascading
        tripMemberRepository.deleteAll(tripMemberRepository.findByTripId(tripId));

        tripRepository.delete(trip);

        return ApiResponse.builder()
                .success(true)
                .timestamp(Instant.now().toString())
                .status(HttpStatus.OK.name())
                .statusCode(HttpStatus.OK.value())
                .build();
    }



    private Trip getTripByTripId(Long tripId){
        return tripRepository.findById(tripId)
                .orElseThrow(()->new BusinessException("Trip not found with id: " +tripId , HttpStatus.NOT_FOUND));
    }

    private User getUserByEmail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(()->new UserNotFoundException("Authenticated user not found with email : " + email));
    }

    private void requireMembership(Long tripId,Long userId){
        if (!tripMemberRepository.existsByTripIdAndUserId(tripId,userId)){
            throw new BusinessException("You are not a member of this trip", HttpStatus.FORBIDDEN);
        }
    }

    private TripResponse toTripResponse(Trip trip){
        return new TripResponse(
                trip.getId(),
                trip.getTitle(),
                trip.getDestination(),
                trip.getDescription(),
                trip.getBudget(),
                trip.getStatus(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getOwner().getId(),
                trip.getOwner().getFullName()
        );

    }
    private void requireOwnership(Trip trip,User user){
        boolean isOwner = trip.getOwner().getId().equals(user.getId());
        if (!isOwner){
            throw new BusinessException("Only the trip owner can perform this action", HttpStatus.FORBIDDEN);
        }
    }

    private TripMemberResponse toMemberResponse(TripMember member){
        return new TripMemberResponse(
                member.getUser().getId(),
                member.getUser().getFullName(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getJoinedAt()
        );
    }

    private void validateDates(LocalDate startDate, LocalDate endDate){
        if (endDate.isBefore(startDate)) {

            throw new BusinessException("End date cannot be before start date" , HttpStatus.BAD_REQUEST);
        }
    }
}