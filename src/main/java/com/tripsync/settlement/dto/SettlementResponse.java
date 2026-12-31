package com.tripsync.settlement.dto;

import com.tripsync.trip.entity.Trip;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SettlementResponse(
        Long id,
        Trip trip,
        User payer,
        User payee,
        BigDecimal amount,
        LocalDateTime settleAt,
        String note
) {

}
