package com.tripsync.expense.controller;

import com.tripsync.auth.security.SecurityUtils;
import com.tripsync.expense.dto.ExpenseRequest;
import com.tripsync.expense.dto.ExpenseResponse;
import com.tripsync.expense.dto.MemberBalanceResponse;
import com.tripsync.expense.service.BalanceService;
import com.tripsync.expense.service.ExpenseService;
import com.tripsync.trip.repository.TripMemberRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trips/{tripId}")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final BalanceService balanceService;
    private  final TripMemberRepository tripMemberRepository;

    @PostMapping("/expenses")
    public ResponseEntity<ExpenseResponse> createExpense(@PathVariable Long tripId, @Valid @RequestBody ExpenseRequest request) throws IllegalAccessException {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ExpenseResponse response = expenseService.createExpense(tripId,currentUserId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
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

}