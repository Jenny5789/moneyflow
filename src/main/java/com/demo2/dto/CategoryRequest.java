package com.demo2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 카테고리 추가·수정 요청 */
public record CategoryRequest(
        @NotBlank(message = "카테고리 이름을 입력해 주세요.")
        @Size(max = 20, message = "카테고리 이름은 20자까지 쓸 수 있습니다.")
        String name,

        @NotBlank(message = "종류를 선택해 주세요.")
        @Pattern(regexp = "INCOME|EXPENSE", message = "종류는 INCOME 또는 EXPENSE 입니다.")
        String type,

        @NotBlank(message = "색상을 선택해 주세요.")
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "색상은 #RRGGBB 형식입니다.")
        String colorCode
) {
}