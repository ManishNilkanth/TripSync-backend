package com.tripsync.trip.service;

import com.tripsync.trip.dto.TripMemberResponse;
import com.tripsync.trip.dto.UpdateMemberRoleRequest;

import java.util.List;

public interface TripMemberService {

    List<TripMemberResponse> getTripMembers(Long tripId, String authenticatedEmail);

    TripMemberResponse updateTripMemberRole(Long tripId, Long targetUserId, String authenticatedEmail, UpdateMemberRoleRequest request);

    void removeTripMember(Long tripId,Long targetUserId,String authenticatedEmail);
}
