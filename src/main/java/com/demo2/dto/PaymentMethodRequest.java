package com.demo2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 결제수단 추가·수정 요청 (active 를 비워 보내면 '사용 중'으로 저장) */
public record PaymentMethodRequest(
        @NotBlank(message = "결제수단 이름을 입력해 주세요.")
        @Size(max = 20, message = "결제수단 이름은 20자까지 쓸 수 있습니다.")
        String name,

        @NotBlank(message = "종류를 선택해 주세요.")
        @Pattern(regexp = "CASH|CHECK_CARD|CREDIT_CARD|ACCOUNT", message = "알 수 없는 결제수단 종류입니다.")
        String type,

        Boolean active
) {
}