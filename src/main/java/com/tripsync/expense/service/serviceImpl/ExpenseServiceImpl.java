package com.tripsync.expense.service.serviceImpl;

import com.tripsync.expense.dto.ExpenseRequest;
import com.tripsync.expense.dto.ExpenseSplitRequest;
import com.tripsync.expense.entity.Expense;
import com.tripsync.expense.entity.ExpenseSplit;
import com.tripsync.expense.repository.ExpenseRepository;
import com.tripsync.expense.repository.ExpenseSplitRepository;
import com.tripsync.expense.service.ExpenseService;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public Expense createExpense(Long tripId, Long paidByUserId, ExpenseRequest request){

        Trip trip = tripRepository.findById(tripId).orElseThrow(()-> new IllegalArgumentException("Trip not found"));

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId,paidByUserId))
        {
            throw  new IllegalArgumentException("Payment User is not a trip member");
        }

        BigDecimal splitTotal = BigDecimal.ZERO;
        Set<Long> userIds = new HashSet<>();

        for (ExpenseSplitRequest splitRequest: request.splits())
        {
            if(splitRequest.shareAmount().signum() < 0)
            {
                throw  new IllegalArgumentException("Split amount can't be negative");
            }
            if(!userIds.add(splitRequest.userId()))
            {
                throw  new IllegalArgumentException("Duplicate user in expense splits");
            }
            if(!tripMemberRepository.existsByTripIdAndUserId(tripId,splitRequest.userId()))
            {
                throw  new IllegalArgumentException("Split user is not a trip member");
            }
            splitTotal = splitTotal.add(splitRequest.shareAmount());
        }

        if(splitTotal.compareTo(request.amount()) != 0)
        {
            throw  new IllegalArgumentException("Split total amount must equal to  expense amount");
        }

        User paidUser = userRepository.findById(paidByUserId).
                orElseThrow(()-> new IllegalArgumentException("User not found"));

        Expense expense = Expense.builder()
                .trip(trip)
                .paidBy(paidUser)
                .title(request.title())
                .description(request.description())
                .category(request.category())
                .amount(request.amount())
                .expenseDate(request.expenseDate())
                .build();

        Expense savedExpense = expenseRepository.save(expense);

        for(ExpenseSplitRequest splitRequest: request.splits())
        {
            User splitUser = userRepository.findById(splitRequest.userId())
                    .orElseThrow(()-> new IllegalArgumentException("User not found"));

            ExpenseSplit expenseSplit = ExpenseSplit.builder()
                    .expense(savedExpense)
                    .user(splitUser)
                    .shareAmount(splitRequest.shareAmount())
                    .build();

            expenseSplitRepository.save(expenseSplit);
        }
        return savedExpense;
    }
}

//todo apply custom exception handling
