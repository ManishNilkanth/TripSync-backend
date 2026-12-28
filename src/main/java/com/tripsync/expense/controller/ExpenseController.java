package com.tripsync.expense.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.expense.dto.ExpenseRequest;
import com.tripsync.expense.dto.MemberBalanceResponse;
import com.tripsync.expense.dto.SettlementRequest;
import com.tripsync.expense.service.BalanceService;
import com.tripsync.expense.service.ExpenseService;
import com.tripsync.expense.service.SettlementService;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final SettlementService settlementService;
    private final BalanceService balanceService;
    private final UserRepository userRepository;
    private  final TripMemberRepository tripMemberRepository;

    @PostMapping("/expenses")
    public ResponseEntity<Void> createExpense(@PathVariable Long tripId, @Valid @RequestBody ExpenseRequest request) throws IllegalAccessException {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        expenseService.createExpense(tripId,currentUserId, request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/balances")
    public ResponseEntity<List<MemberBalanceResponse>> getBalance(@PathVariable Long tripId)
    {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, currentUserId))
        {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(balanceService.getBalance(tripId));
    }

    @PostMapping("/settlements")
    public ResponseEntity<Void> createSettlement(@PathVariable Long tripId, @RequestBody SettlementRequest request)
    {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        settlementService.createSettlement(tripId, currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}