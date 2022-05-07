package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties
@Builder
public class AddressDto implements Serializable {
    @ValidUUID(groups = {DependencyCheck.class}, value = "address")
    private String id;
    private String number;
    private String residency;
    private String street;
    private String state;
    private String city;
    private String country;
    @JsonProperty("pincode")
    private String pinCode;
    @ValidUUID(groups = {CreationCheck.class}, value = "user")
    private String userId;
}
