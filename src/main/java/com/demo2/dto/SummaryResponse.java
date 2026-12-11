package com.demo2.dto;

/**
 * 대시보드 요약 카드에 보여줄 값
 *
 * @param budgetAmount    그 달 예산 (없으면 null)
 * @param budgetUsageRate 예산 사용률 % (예산이 없으면 null)
 * @param budgetStatus    NONE(예산 없음) / OK / WARNING(80% 이상) / OVER(100% 초과)
 */
public record SummaryResponse(
        int year,
        int month,
        long totalIncome,
        long totalExpense,
        long netIncome,
        Long budgetAmount,
        Integer budgetUsageRate,
        String budgetStatus
) {
}