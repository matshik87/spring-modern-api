package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AuthorizationEntity;
import com.modernapi.model.dto.PaymentDto;

import java.util.Optional;

public interface PaymentService extends BaseService {
    Optional<AuthorizationEntity> authorize(PaymentDto paymentRequest);

    Optional<AuthorizationEntity> findAuthorizationForOrder(String orderId);
}
