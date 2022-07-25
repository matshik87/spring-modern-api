package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.PaymentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "payment", schema = "ecomm")
public class PaymentEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @Column(name = "authorized")
    private Boolean authorized;
    @Column(name = "message")
    private String message;
    @OneToOne(mappedBy = "payment")
    private OrderEntity order;

    public static PaymentEntity toEntity(AuthorizationEntity authorizationEntity, OrderEntity orderEntity) {
        return PaymentEntity.builder()
                .authorized(authorizationEntity.isAuthorized())
                .message(authorizationEntity.getMessage())
                .order(orderEntity)
                .build();
    }

    public PaymentDto toDto() {
        return PaymentDto.builder()
                .orderId(order.getId().toString())
                .address(order.getAddress().toDto())
                .amount(order.getTotal())
                .card(order.getCard().toDto())
                .customer(order.getCustomer().toCustomerInfo())
                .build();
    }
}
