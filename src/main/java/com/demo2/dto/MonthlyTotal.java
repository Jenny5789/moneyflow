package com.demo2.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 한 달의 수입·지출 합계 (SQL 집계 결과를 담는 그릇)
 */
@Getter
@Setter
public class MonthlyTotal {
    private String month;          // "2026-12" (6개월 추이에서 사용)
    private long totalIncome;
    private long totalExpense;
}