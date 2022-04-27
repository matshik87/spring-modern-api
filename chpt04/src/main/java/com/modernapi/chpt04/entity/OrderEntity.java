package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.OrderDto;
import com.modernapi.model.dto.OrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders", schema = "ecomm")
@Builder
public class OrderEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id")
    @Type(type = "uuid-char")
    private UUID id;
    @Column(name = "order_date")
    private Timestamp orderDate;
    @Column(name = "total")
    private BigDecimal total;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private OrderStatusEnum status;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private AddressEntity address;
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "customer_id")
    private UserDetailsEntity customer;
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "card_id")
    private CardEntity card;
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "payment_id")
    private PaymentEntity payment;
    @OneToOne
    @JoinColumn(name = "shipment_id")
    private ShipmentEntity shipment;
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(schema = "ecomm", name = "order_item", joinColumns = {@JoinColumn(name = "order_id")}, inverseJoinColumns = {@JoinColumn(name = "item_id")})
    @Builder.Default
    private List<ItemEntity> items = new ArrayList<>();
    @OneToOne(mappedBy = "order")
    private AuthorizationEntity authorization;

    public static OrderEntity toEntity(OrderDto orderDto, UserDetailsEntity userEntity) {
        return OrderEntity.builder()
                .id(StringUtils.isBlank(orderDto.getId()) ? null : UUID.fromString(orderDto.getId()))
                .address(AddressEntity.dtoToEntity(orderDto.getAddress()))
                .card(CardEntity.toEntity(orderDto.getCard(), userEntity))
                .items(orderDto.getItems().stream().map(ItemEntity::toEntity).collect(Collectors.toList()))
                .build();
    }

    public OrderDto toDto() {
        return OrderDto.builder()
                .id(id != null ? id.toString(): null)
                .address(address.toDto())
                .card(card.toDto())
                .items(items.stream().map(ItemEntity::toDto).collect(Collectors.toList()))
                .build();
    }
}
