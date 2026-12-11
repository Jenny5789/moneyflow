package com.demo2.mapper;

import com.demo2.domain.PaymentMethod;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PaymentMethodMapper {

    /** activeOnly 가 true면 사용 중인 결제수단만 */
    List<PaymentMethod> findByUserId(@Param("userId") Long userId, @Param("activeOnly") boolean activeOnly);

    PaymentMethod findById(Long id);

    void insert(PaymentMethod paymentMethod);

    void update(PaymentMethod paymentMethod);
}