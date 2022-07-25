package com.modernapi.chpt04.service;

import com.modernapi.chpt04.entity.AuthorizationEntity;
import com.modernapi.chpt04.entity.OrderEntity;
import com.modernapi.chpt04.repository.AuthorizationRepository;
import com.modernapi.model.dto.CustomerInfoDto;
import com.modernapi.model.dto.OrderDto;
import com.modernapi.model.dto.PaymentDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class AuthorizationServiceImpl implements AuthorizationService {
    private final AuthorizationRepository authorizationRepository;
    private final Clock systemClock;

    @Autowired
    public AuthorizationServiceImpl(AuthorizationRepository authorizationRepository, Clock systemClock) {
        this.authorizationRepository = authorizationRepository;
        this.systemClock = systemClock;
    }

    @Override
    public Optional<AuthorizationEntity> authorize(PaymentDto paymentDto, OrderEntity orderEntity) {
        return Optional.of(validatePayment(paymentDto, orderEntity));
    }

    @Override
    public Optional<AuthorizationEntity> getByOrderId(String orderId) {
        UUID orderUUID = convertToUUID(orderId);
        log.info("Obtaining authorization for order id: {}", orderId);
        return authorizationRepository.findByOrderId(orderUUID);
    }

    private AuthorizationEntity validatePayment(PaymentDto paymentDto, OrderEntity orderEntity) {
        AuthorizationEntity.AuthorizationEntityBuilder authorizationEntityBuilder = AuthorizationEntity.builder();
        OrderDto orderDto = orderEntity.toDto();
        //TODO: dokoncz walidacje
        boolean isValid = validateOrderId(paymentDto.getOrderId(), orderDto.getId(), authorizationEntityBuilder) &&
                validateCustomerInfo(paymentDto.getCustomer(), orderEntity.getCustomer().toCustomerInfo(), authorizationEntityBuilder);
        if (isValid) {
            authorizationEntityBuilder.message("Payment is valid");
        }
        authorizationEntityBuilder.time(Timestamp.from(systemClock.instant())).order(orderEntity);
        return authorizationEntityBuilder.build();
    }

    private boolean validateOrderId(String orderIdPayment, String orderIdEntity, AuthorizationEntity.AuthorizationEntityBuilder authorizationEntityBuilder) {
        boolean isValid = StringUtils.equals(orderIdPayment, orderIdEntity);
        if (!isValid) {
            log.error("Order id mismatch");
            authorizationEntityBuilder.message("Transaction has failed").error("Order id is different");
        }
        return isValid;
    }

    private boolean validateCustomerInfo(CustomerInfoDto paymentCustomerInfo, CustomerInfoDto orderCustomerInfo,
                                         AuthorizationEntity.AuthorizationEntityBuilder authorizationEntityBuilder) {
        boolean isValid = Objects.equals(paymentCustomerInfo, orderCustomerInfo);
        if (!isValid) {
            log.error("Customer Info mismatch");
            authorizationEntityBuilder.message("Transaction has failed").error("Customer info differs");
        }
        return isValid;
    }
}
