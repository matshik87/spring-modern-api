package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.AuthorizationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "authorization", schema = "ecomm")
public class AuthorizationEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id")
    private OrderEntity order;
    @Column(name = "authorized")
    private boolean authorized;
    @Column(name = "time")
    private Timestamp time;
    @Column(name = "message")
    private String message;
    @Column(name = "error")
    private String error;

    public static AuthorizationEntity toEntity(AuthorizationDto authorizationDto, OrderEntity orderEntity) {
        return AuthorizationEntity.builder()
                .order(orderEntity)
                .authorized(authorizationDto.getAuthorized())
                .time(Timestamp.valueOf(authorizationDto.getTime()))
                .message(authorizationDto.getMessage())
                .error(authorizationDto.getError())
                .build();
    }

    public static AuthorizationDto toDto(AuthorizationEntity authorization) {
        return AuthorizationDto.builder()
                .orderId(authorization.getOrder().getId().toString())
                .authorized(authorization.isAuthorized())
                .time(authorization.getTime().toString())
                .message(authorization.getMessage())
                .error(authorization.getError())
                .build();
    }
}
