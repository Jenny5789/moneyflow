package com.demo2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

/** 월 예산 저장 요청 */
public record BudgetRequest(
        @NotBlank(message = "예산을 정할 달을 알려 주세요.")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "달은 YYYY-MM 형식입니다. 예) 2026-12")
        String budgetMonth,

        @NotNull(message = "예산 금액을 입력해 주세요.")
        @PositiveOrZero(message = "예산은 0원 이상이어야 합니다.")
        Long targetAmount
) {
}