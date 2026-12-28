package com.tripsync.expense.service.serviceImpl;

import ch.qos.logback.core.rolling.TriggeringPolicy;
import com.tripsync.exceptions.BusinessException;
import com.tripsync.exceptions.UserNotFoundException;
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
import org.springframework.http.HttpStatus;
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
            throw new BusinessException("Payer and Payee cannot be same user" , HttpStatus.BAD_REQUEST);
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(()-> new BusinessException(
                        String.format("Trip not found by trip Id : %d",tripId),
                        HttpStatus.NOT_FOUND
                ));

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, payerId))
        {
            throw new BusinessException("Payer is not the member of this trip" , HttpStatus.BAD_REQUEST);
        }
        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, request.payeeId()))
        {
            throw new BusinessException("Payee is not the member of this trip" , HttpStatus.BAD_REQUEST);
        }

        User payer = userRepository.findById(payerId)
                .orElseThrow(()-> new UserNotFoundException(
                        String.format("Payer not found with user Id : %d", payerId)
                ));

        User payee = userRepository.findById(request.payeeId())
                .orElseThrow(()-> new UserNotFoundException(
                        String.format("Payee not found with user Id : %d", request.payeeId())
                ));

        Settlement settlement = Settlement.builder()
                .trip(trip)
                .payer(payer)
                .payee(payee)
                .amount(request.amount())
                .note(request.note())
                .settleAt(LocalDateTime.now())
                .build();

        return settlementRepository.save(settlement);
    }
}
