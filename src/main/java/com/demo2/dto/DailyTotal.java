package com.demo2.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 하루의 수입·지출 합계 (캘린더 칸 하나)
 */
@Getter
@Setter
public class DailyTotal {
    private LocalDate transactionDate;
    private long totalIncome;
    private long totalExpense;
}