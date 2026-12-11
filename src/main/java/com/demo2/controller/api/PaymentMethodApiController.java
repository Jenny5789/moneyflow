package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.domain.PaymentMethod;
import com.demo2.dto.PaymentMethodRequest;
import com.demo2.service.PaymentMethodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * 결제수단 REST API (삭제 대신 active=false 로 숨겨요)
 */
@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodApiController {

    private final PaymentMethodService paymentMethodService;

    /** GET /api/payment-methods?activeOnly=true */
    @GetMapping
    public ApiResponse<List<PaymentMethod>> list(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                 @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ApiResponse.ok(paymentMethodService.findAll(loginUser.id(), activeOnly));
    }

    /** POST /api/payment-methods  { name, type } */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentMethod>> create(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                             @Valid @RequestBody PaymentMethodRequest request) {
        PaymentMethod saved = paymentMethodService.create(loginUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(saved, "결제수단을 추가했습니다."));
    }

    /** PUT /api/payment-methods/{id}  { name, type, active } */
    @PutMapping("/{id}")
    public ApiResponse<PaymentMethod> update(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                             @PathVariable Long id,
                                             @Valid @RequestBody PaymentMethodRequest request) {
        return ApiResponse.ok(paymentMethodService.update(loginUser.id(), id, request), "결제수단을 수정했습니다.");
    }
}