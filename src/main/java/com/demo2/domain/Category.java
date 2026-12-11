package com.demo2.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** categories 테이블 한 줄 */
@Getter
@Setter
@NoArgsConstructor           // MyBatis가 객체를 만들 때 필요
public class Category {
    private Long id;
    private Long userId;
    private String name;
    private String type;         // INCOME / EXPENSE
    private String colorCode;    // 예) #EF4444

    public Category(Long userId, String name, String type, String colorCode) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.colorCode = colorCode;
    }
}