package com.tripsync.trip.service;

import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.TripMemberResponse;
import com.tripsync.trip.dto.UpdateMemberRoleRequest;

import java.util.List;

public interface TripMemberService {

    List<TripMemberResponse> getTripMembers(Long tripId, String authenticatedEmail);

    TripMemberResponse updateTripMemberRole(Long tripId, Long targetUserId, String authenticatedEmail, UpdateMemberRoleRequest request);

    ApiResponse removeTripMember(Long tripId, Long targetUserId, String authenticatedEmail);
}
