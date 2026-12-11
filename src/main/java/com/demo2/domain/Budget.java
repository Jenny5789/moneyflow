package com.demo2.domain;

import lombok.Getter;
import lombok.Setter;

/** budgets 테이블 한 줄 */
@Getter
@Setter
public class Budget {
    private Long id;
    private Long userId;
    private String budgetMonth;      // "2026-12"
    private Long targetAmount;       // 목표 지출 금액
}