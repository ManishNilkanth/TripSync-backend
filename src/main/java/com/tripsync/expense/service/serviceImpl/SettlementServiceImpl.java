package com.tripsync.expense.service.serviceImpl;

import ch.qos.logback.core.rolling.TriggeringPolicy;
import com.tripsync.expense.dto.SettlementRequest;
import com.tripsync.expense.entity.Settlement;
import com.tripsync.expense.repository.SettlementRepository;
import com.tripsync.expense.service.SettlementService;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {

    private final SettlementRepository settlementRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public Settlement createSettlement(Long tripId, Long payerId, SettlementRequest request) {

        if(payerId.equals(request.payeeId()))
        {
            throw new IllegalArgumentException("Payer and Payee cannot be same user");
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(()-> new IllegalArgumentException("Trip not found"));

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, payerId))
        {
            throw new IllegalArgumentException("Payer is not the member of this trip");
        }
        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, request.payeeId()))
        {
            throw new IllegalArgumentException("Payee is not the member of this trip");
        }

        User payer = userRepository.findById(payerId)
                .orElseThrow(()-> new IllegalArgumentException("Payer not found"));

        User payee = userRepository.findById(request.payeeId())
                .orElseThrow(()-> new IllegalArgumentException("payee not found"));


        Settlement settlement = Settlement.builder()
                .trip(trip)
                .payer(payer)
                .payee(payee)
                .amount(request.amount())
                .note(request.note())
                .settleAt(LocalDateTime.now())  //Todo may need improvement
                .build();


        return settlementRepository.save(settlement);
    }
}
