package com.tripsync.expense.service;

import com.tripsync.expense.dto.ExpenseRequest;
import com.tripsync.expense.dto.ExpenseResponse;
import com.tripsync.expense.entity.Expense;

public interface ExpenseService {

    ExpenseResponse createExpense(Long tripId, Long paidByUserId, ExpenseRequest request) throws IllegalAccessException;
}
