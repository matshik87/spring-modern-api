package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties
public class AddAddressDto extends AddressDto {

    private String userId;

    @Builder(builderMethodName = "addAddressReqBuilder")
    public AddAddressDto(String id, String number, String residency, String street, String state, String city, String country, String pinCode, String userId) {
        super(id, number, residency, street, state, city, country, pinCode);
        this.userId = userId;
    }
}
