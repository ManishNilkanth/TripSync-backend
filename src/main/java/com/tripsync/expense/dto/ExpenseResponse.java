package com.tripsync.expense.dto;

import com.tripsync.expense.entity.ExpenseCategory;
import com.tripsync.trip.entity.Trip;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
         Long id,
         Long  tripId,
         Long paidById,
         String title,
         String description,
         ExpenseCategory category,
         BigDecimal amount,
         LocalDate expenseDate
) {
}
