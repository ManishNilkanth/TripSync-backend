package com.tripsync.expense.controller;

import com.tripsync.expense.dto.ExpenseRequest;
import com.tripsync.expense.service.BalanceService;
import com.tripsync.expense.service.ExpenseService;
import com.tripsync.expense.service.SettlementService;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final SettlementService settlementService;
    private final BalanceService balanceService;
    private final UserRepository userRepository;
    private  final TripMemberRepository tripMemberRepository;

    private ResponseEntity<Void> createExpense(
            @PathVariable Long tripId,
            @Valid @RequestBody ExpenseRequest request
//            Authentication authentication
            )
    {
       return null;
    }
}
