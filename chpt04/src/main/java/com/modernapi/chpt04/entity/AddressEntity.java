package com.modernapi.chpt04.entity;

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
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ecomm.address")
public class AddressEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Type(type = "uuid-char")
    @Column(name = "id")
    private UUID id;
    @NotBlank
    @Column(name = "number")
    private String number;
    @NotBlank
    @Column(name = "residency")
    private String residency;
    @NotBlank
    @Column(name = "street")
    private String street;
    @NotBlank
    @Column(name = "city")
    private String city;
    @NotBlank
    @Column(name = "state")
    private String state;
    @NotBlank
    @Column(name = "country")
    private String country;
    @NotBlank
    @Column(name = "pincode")
    private String pinCode;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "address")
    @Builder.Default
    private List<OrderEntity> orders = new ArrayList<>();
}
