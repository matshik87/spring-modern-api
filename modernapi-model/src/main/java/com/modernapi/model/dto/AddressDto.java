package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties
public class AddressDto implements Serializable {
    private String id;
    private String number;
    private String residency;
    private String street;
    private String state;
    private String city;
    private String country;
    @JsonProperty("pincode")
    private String pinCode;

    @Builder
    public AddressDto(String id, String number, String residency, String street, String state, String city, String country, String pinCode) {
        this.id = id;
        this.number = number;
        this.residency = residency;
        this.street = street;
        this.state = state;
        this.city = city;
        this.country = country;
        this.pinCode = pinCode;
    }
}
