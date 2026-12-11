package com.demo2.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** payment_methods 테이블 한 줄 */
@Getter
@Setter
@NoArgsConstructor
public class PaymentMethod {
    private Long id;
    private Long userId;
    private String name;
    private String type;         // CASH / CHECK_CARD / CREDIT_CARD / ACCOUNT
    private Boolean active;      // false면 목록에서 숨김

    public PaymentMethod(Long userId, String name, String type) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.active = true;
    }
}