package com.tripsync.expense.service;

import com.tripsync.expense.dto.MemberBalanceResponse;

import java.util.List;

public interface BalanceService {

    List<MemberBalanceResponse> getBalance(Long tripId);
}
