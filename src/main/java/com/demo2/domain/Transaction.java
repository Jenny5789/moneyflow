package com.demo2.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** transactions 테이블 한 줄 + 목록에 함께 보여줄 이름들 */
@Getter
@Setter
public class Transaction {
    private Long id;
    private Long userId;
    private Long categoryId;          // 카테고리가 지워졌으면 null (미분류)
    private Long paymentMethodId;
    private String type;              // INCOME / EXPENSE
    private Long amount;
    private LocalDate transactionDate;
    private String memo;

    // ---- 아래는 조회할 때 JOIN 으로 함께 가져오는 값 (테이블 커럼 아님) ----
    private String categoryName;
    private String categoryColor;
    private String paymentMethodName;
}