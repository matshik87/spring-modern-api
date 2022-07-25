package com.modernapi.chpt04.service;

import com.modernapi.chpt04.controller.handler.ResourceNotFoundException;
import com.modernapi.chpt04.controller.handler.ResourceType;
import com.modernapi.chpt04.entity.AuthorizationEntity;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.entity.PaymentEntity;
import com.modernapi.chpt04.repository.PaymentRepository;
import com.modernapi.model.dto.PaymentDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final AuthorizationService authorizationService;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderService orderService, AuthorizationService authorizationService) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.authorizationService = authorizationService;
    }

    @Override
    public Optional<AuthorizationEntity> authorize(PaymentDto paymentRequest) {
        OrderEntity orderEntity = orderService.getByOrderId(paymentRequest.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceType.ORDER, paymentRequest.getOrderId()));
        Optional<AuthorizationEntity> authorize = authorizationService.authorize(paymentRequest, orderEntity);
        authorize.ifPresent(authorizationEntity -> paymentRepository.save(PaymentEntity.toEntity(authorizationEntity, orderEntity)));
        return authorize;
    }

    @Override
    public Optional<AuthorizationEntity> findAuthorizationForOrder(String orderId) {
        log.info("Obtaining payment authorization for order: {}", orderId);
        return authorizationService.getByOrderId(orderId);
    }
}
