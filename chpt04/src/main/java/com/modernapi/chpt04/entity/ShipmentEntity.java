package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.ShipmentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.sql.Timestamp;
import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "shipment", schema = "ecomm")
public class ShipmentEntity {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id")
    @Type(type = "uuid-char")
    private UUID id;
    @Column(name = "est_delivery_date")
    private Timestamp estimatedDeliveryDate;
    @Size(message = "Carrier name must consist of {min}-{max} characters", min = 3, max = 24)
    @NotBlank(message = "Carrier is required.")
    @Column(name = "carrier")
    private String carrier;

    public static ShipmentEntity toEntity(ShipmentDto dto) {
        return ShipmentEntity.builder()
                .id(isBlank(dto.getOrderId()) ? null : UUID.fromString(dto.getOrderId()))
                .estimatedDeliveryDate(isBlank(dto.getEstDeliveryDate()) ? null : Timestamp.valueOf(dto.getEstDeliveryDate()))
                .carrier(dto.getCarrier())
                .build();
    }

    public ShipmentDto toDto() {
        return ShipmentDto.builder()
                .orderId(id != null ? id.toString() : null)
                .estDeliveryDate(estimatedDeliveryDate != null ? estimatedDeliveryDate.toString() : null)
                .carrier(carrier)
                .build();
    }
}
