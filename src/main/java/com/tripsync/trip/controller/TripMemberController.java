package com.tripsync.trip.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.trip.dto.TripMemberResponse;
import com.tripsync.trip.dto.UpdateMemberRoleRequest;
import com.tripsync.trip.service.TripMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}/members")
public class TripMemberController {

    private final TripMemberService tripMemberService;

    @GetMapping
    public ResponseEntity<List<TripMemberResponse>> getMembers(@PathVariable Long tripId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        return ResponseEntity.ok(tripMemberService.getTripMembers(tripId, currentUserEmail));
    }

    @PatchMapping("/{memberId}/role")
    public ResponseEntity<TripMemberResponse> updateMemberRole(@PathVariable Long tripId,
                                                               @PathVariable Long memberId,
                                                               @Valid @RequestBody UpdateMemberRoleRequest request
    ){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        return ResponseEntity.ok(tripMemberService.updateTripMemberRole(tripId,memberId,currentUserEmail,request));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<ApiResponse> removeMember(@PathVariable Long tripId, @PathVariable Long memberId){
        String currentUserEmail = SecurityUtils.getCurrentUserEmail();

        tripMemberService.removeTripMember(tripId, memberId, currentUserEmail);
        return ResponseEntity.noContent().build();
    }
}
