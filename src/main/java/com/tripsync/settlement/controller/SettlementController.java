package com.tripsync.settlement.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.common.response.ApiResponse;
import com.tripsync.settlement.dto.SettlementRequest;
import com.tripsync.settlement.dto.SettlementResponse;
import com.tripsync.settlement.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}")
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping("/settlements")
    public ResponseEntity<SettlementResponse> createSettlement(@PathVariable Long tripId, @RequestBody SettlementRequest request)
    {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        SettlementResponse response = settlementService.createSettlement(tripId, currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
