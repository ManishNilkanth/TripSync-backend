package com.tripsync.settlement.service;

import com.tripsync.settlement.dto.SettlementRequest;
import com.tripsync.settlement.dto.SettlementResponse;
import com.tripsync.settlement.entity.Settlement;

public interface SettlementService {

   SettlementResponse createSettlement(Long tripId, Long payerId, SettlementRequest request);
}
