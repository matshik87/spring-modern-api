package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.ItemDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "item", schema = "ecomm")
@Builder
public class ItemEntity {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @ManyToOne
    @JoinColumn(name = "product_id", referencedColumnName = "id")
    private ProductEntity product;
    @Column(name = "quantity")
    private Integer quantity;
    @Column(name = "unit_price")
    private BigDecimal unitPrice;
    @ManyToMany(mappedBy = "items")
    @Builder.Default
    private List<CartEntity> carts = new ArrayList<>();
    @ManyToMany(mappedBy = "items")
    @Builder.Default
    private List<OrderEntity> orders = new ArrayList<>();

    public static ItemEntity toEntity(ItemDto itemDto) {
        return ItemEntity.builder().id(StringUtils.isBlank(itemDto.getId()) ? null : UUID.fromString(itemDto.getId()))
                .quantity(itemDto.getQuantity())
                .unitPrice(BigDecimal.valueOf(itemDto.getUnitPrice()))
                .build();
    }

    public ItemDto toDto() {
        return ItemDto.builder()
                .id(id != null ? id.toString() : null)
                .quantity(quantity)
                .unitPrice(unitPrice.doubleValue())
                .build();
    }
}
