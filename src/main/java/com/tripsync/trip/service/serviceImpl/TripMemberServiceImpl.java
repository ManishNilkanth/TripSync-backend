package com.tripsync.trip.service.serviceImpl;

import com.tripsync.common.exceptions.BusinessException;
import com.tripsync.common.exceptions.UserNotFoundException;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.TripMemberResponse;
import com.tripsync.trip.dto.TripResponse;
import com.tripsync.trip.dto.UpdateMemberRoleRequest;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.entity.TripMemberRole;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.trip.service.TripMemberService;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripMemberServiceImpl implements TripMemberService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TripMemberResponse> getTripMembers(Long tripId, String authenticatedEmail){

        User user = getUserByEmail(authenticatedEmail);

        getTripByTripId(tripId);

        requireMembership(tripId,user.getId());

        List<TripMemberResponse> tripMemberResponses =  tripMemberRepository.findByTripId(tripId)
                .stream()
                .map(this::toMemberResponse).toList();

        return tripMemberResponses;
    }

    @Override
    public TripMemberResponse updateTripMemberRole(Long tripId, Long targetUserId, String authenticatedEmail, UpdateMemberRoleRequest request){

        User actor = getUserByEmail(authenticatedEmail);

        Trip trip = getTripByTripId(tripId);

        requireOwnership(trip,actor);

        if (request.role()== TripMemberRole.OWNER){
            throw new BusinessException("OWNER role cannot be assigned through this endpoint", HttpStatus.BAD_REQUEST);
        }

        TripMember target = tripMemberRepository.findByTripIdAndUserId(tripId,targetUserId)
                .orElseThrow(()-> new UserNotFoundException("Trip member not found"));

        if (target.getRole()==TripMemberRole.OWNER){
            throw new BusinessException("The owner role cannot be changed here", HttpStatus.BAD_REQUEST);
        }

        target.setRole(request.role());
        TripMember saved = tripMemberRepository.save(target);
        return  toMemberResponse(saved);
    }

    @Override
    public ApiResponse removeTripMember(Long tripId, Long targetUserId, String authenticatedEmail){

        User actor = getUserByEmail(authenticatedEmail);

        Trip trip = getTripByTripId(tripId);

        requireOwnership(trip,actor);

        TripMember target = tripMemberRepository.findByTripIdAndUserId(tripId,targetUserId)
                .orElseThrow(()->new UserNotFoundException("Trip member not found with member Id : " + targetUserId));

        if (target.getRole()==TripMemberRole.OWNER){
            throw new BusinessException("Trip owner cannot be removed" , HttpStatus.BAD_REQUEST);
        }

        tripMemberRepository.delete(target);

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


}
