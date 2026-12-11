package com.demo2.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 카테고리별 합계 (통계 화면의 원형 차트 + 순위표)
 */
@Getter
@Setter
public class CategoryStat {
    private Long categoryId;         // 미분류면 null
    private String categoryName;
    private String colorCode;
    private long totalAmount;
    private int ratio;               // 전체 중 몇 % 인지 (서비스에서 계산)
}