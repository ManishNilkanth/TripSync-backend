package com.tripsync.expense.service;

import com.tripsync.expense.dto.SettlementRequest;
import com.tripsync.expense.entity.Settlement;

public interface SettlementService {

   Settlement createSettlement(Long tripId, Long payerId, SettlementRequest request);
}
