package com.demo2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** 거래 등록·수정 요청 */
public record TransactionRequest(
        @NotBlank(message = "수입/지출을 선택해 주세요.")
        @Pattern(regexp = "INCOME|EXPENSE", message = "종류는 INCOME 또는 EXPENSE 입니다.")
        String type,

        @NotNull(message = "금액을 입력해 주세요.")
        @Positive(message = "금액은 0보다 커야 합니다.")
        Long amount,

        @NotNull(message = "날짜를 선택해 주세요.")
        LocalDate transactionDate,          // "2026-12-01" 형식의 문자열이 자동으로 바뀌어요

        @NotNull(message = "카테고리를 선택해 주세요.")
        Long categoryId,

        @NotNull(message = "결제수단을 선택해 주세요.")
        Long paymentMethodId,

        @Size(max = 255, message = "메모는 255자까지 쓸 수 있습니다.")
        String memo
) {
}