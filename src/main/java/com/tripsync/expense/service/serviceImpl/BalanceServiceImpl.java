package com.tripsync.expense.service.serviceImpl;

import com.tripsync.expense.dto.MemberBalanceResponse;
import com.tripsync.expense.entity.Expense;
import com.tripsync.expense.entity.ExpenseSplit;
import com.tripsync.settlement.entity.Settlement;
import com.tripsync.expense.repository.ExpenseRepository;
import com.tripsync.expense.repository.ExpenseSplitRepository;
import com.tripsync.settlement.repository.SettlementRepository;
import com.tripsync.expense.service.BalanceService;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.repository.TripMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final TripMemberRepository tripMemberRepository;
    private final ExpenseRepository expenseRepository;
    private  final ExpenseSplitRepository expenseSplitRepository;
    private  final SettlementRepository settlementRepository;

    @Override
    public List<MemberBalanceResponse> getBalance(Long tripId) {
        List<TripMember> members = tripMemberRepository.findByTripId(tripId);
        List<Expense> expenses = expenseRepository.findByTripIdOrderByExpenseDateDesc(tripId);
        List<Settlement> settlements = settlementRepository.findByTripIdOrderBySettleAtDesc(tripId);

        List<MemberBalanceResponse> results = new ArrayList<>();

        for(TripMember member: members)
        {
            Long userId = member.getUser().getId();

            BigDecimal totalPaid = expenses.stream()
                    .filter(expense -> expense.getPaidBy().getId().equals(userId))
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            List<ExpenseSplit> splits = expenseSplitRepository.findByExpenseTripIdAndUserId(tripId, userId);

            BigDecimal totalShare = splits.stream()
                    .map(ExpenseSplit::getShareAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            BigDecimal settlementSent = settlements.stream()
                    .filter(settlement -> settlement.getPayer().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            BigDecimal settlementReceived = settlements.stream()
                    .filter(settlement -> settlement.getPayee().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            // netBalance = totalExpenseAmount - totalShare + settlementSend - settlementReceived;
            BigDecimal netBalance = totalPaid
                    .subtract(totalShare)
                    .add(settlementSent)
                    .subtract(settlementReceived);

            results.add(new MemberBalanceResponse(
                    userId,
                    member.getUser().getFullName(),
                    totalPaid,
                    totalShare,
                    settlementSent,
                    settlementReceived,
                    netBalance));
        }

        return results;
    }
}
