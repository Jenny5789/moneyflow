package com.demo2.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 거래 내역 검색 조건.
 * 주소의 ?year=2026&month=12&type=EXPENSE&keyword=점심&page=1 같은 값이 자동으로 채워져요.
 * MyBatis XML 에서는 #{startDate}, #{offset} 처럼 getter 이름으로 꺼내 써요.
 */
@Getter
@Setter
public class TransactionSearch {

    private Long userId;              // 컨트롤러가 로그인 정보로 채워요 (주소로 받지 않음)

    @Min(value = 2000, message = "연도를 확인해 주세요.")
    @Max(value = 2100, message = "연도를 확인해 주세요.")
    private Integer year;

    @Min(value = 1, message = "월은 1~12 사이여야 합니다.")
    @Max(value = 12, message = "월은 1~12 사이여야 합니다.")
    private Integer month;

    private String type;              // INCOME / EXPENSE / (비우면 전체)
    private Long categoryId;
    private Long paymentMethodId;
    private String keyword;           // 메모 검색어
    private int page = 1;
    private int size = 10;

    /** 검색할 달 (값이 없으면 이번 달) */
    public YearMonth getYearMonth() {
        if (year == null || month == null) {
            return YearMonth.now();
        }
        return YearMonth.of(year, month);
    }

    /** 그 달 1일 */
    public LocalDate getStartDate() {
        return getYearMonth().atDay(1);
    }

    /** 다음 달 1일 (이 날짜 '전'까지 검색) */
    public LocalDate getEndDate() {
        return getStartDate().plusMonths(1);
    }

    /** 몇 번째 줄부터 가져올지 (1페이지 → 0, 2페이지 → size) */
    public int getOffset() {
        return (page - 1) * size;
    }

    // TransactionSearch : import org.springframework.format.annotation.DateTimeFormat; 추가
    // keyword 필드 아래에 추가
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;           // 특정 하루만 볼 때 (캘린더). 예) 2026-12-01
}