package com.modernapi.chpt04.entity;

import com.modernapi.model.dto.AddressDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.Objects.isNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "address", schema = "ecomm")
public class AddressEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @NotBlank(message = "{address.number.not-blank}")
    @Column(name = "number")
    private String number;
    @NotBlank(message = "{address.residency.not-blank}")
    @Column(name = "residency")
    private String residency;
    @NotBlank(message = "{address.street.not-blank}")
    @Column(name = "street")
    private String street;
    @NotBlank(message = "{address.city.not-blank}")
    @Column(name = "city")
    private String city;
    @NotBlank(message = "{address.state.not-blank}")
    @Column(name = "state")
    private String state;
    @NotBlank(message = "{address.country.not-blank}")
    @Column(name = "country")
    private String country;
    @NotBlank(message = "{address.pin-code.not-blank}")
    @Column(name = "pincode")
    private String pinCode;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "address")
    @Builder.Default
    private List<OrderEntity> orders = new ArrayList<>();

    public AddressDto toDto() {
        return AddressDto.builder()
                .id(isNull(id) ? null : id.toString())
                .country(country)
                .number(number)
                .pinCode(pinCode)
                .residency(residency)
                .city(city)
                .state(state)
                .street(street)
                .build();
    }

    public static Optional<AddressEntity> dtoToEntity(AddressDto addressDto) {
        if (isNull(addressDto)) {
            return Optional.empty();
        }
        return Optional.of(AddressEntity.builder()
                .id(isNull(addressDto.getId()) ? null : UUID.fromString(addressDto.getId()))
                .country(addressDto.getCountry())
                .city(addressDto.getCity())
                .number(addressDto.getNumber())
                .pinCode(addressDto.getPinCode())
                .residency(addressDto.getResidency())
                .state(addressDto.getState())
                .street(addressDto.getStreet())
                .build());
    }
}
