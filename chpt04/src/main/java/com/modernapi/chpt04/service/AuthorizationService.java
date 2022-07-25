package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AuthorizationEntity;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.model.dto.PaymentDto;

import javax.transaction.Transactional;
import java.util.Optional;

public interface AuthorizationService extends BaseService {
    @Transactional
    Optional<AuthorizationEntity> authorize(PaymentDto paymentDto, OrderEntity orderEntity);

    Optional<AuthorizationEntity> getByOrderId(String orderId);
}
