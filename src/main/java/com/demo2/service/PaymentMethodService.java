package com.demo2.service;

import com.demo2.common.ApiException;
import com.demo2.domain.PaymentMethod;
import com.demo2.dto.PaymentMethodRequest;
import com.demo2.mapper.PaymentMethodMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodMapper paymentMethodMapper;

    public List<PaymentMethod> findAll(Long userId, boolean activeOnly) {
        return paymentMethodMapper.findByUserId(userId, activeOnly);
    }

    public PaymentMethod create(Long userId, PaymentMethodRequest request) {
        PaymentMethod method = new PaymentMethod(userId, request.name(), request.type());
        if (request.active() != null) {
            method.setActive(request.active());
        }
        paymentMethodMapper.insert(method);
        return method;
    }

    public PaymentMethod update(Long userId, Long id, PaymentMethodRequest request) {
        PaymentMethod method = getOwned(userId, id);
        method.setName(request.name());
        method.setType(request.type());
        if (request.active() != null) {
            method.setActive(request.active());
        }
        paymentMethodMapper.update(method);
        return method;
    }

    /** 내 결제수단이 맞는지 확인하고 돌려줘요 */
    public PaymentMethod getOwned(Long userId, Long id) {
        PaymentMethod method = paymentMethodMapper.findById(id);
        if (method == null || !method.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "결제수단을 찾을 수 없습니다.");
        }
        return method;
    }
}
