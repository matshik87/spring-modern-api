package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties
@Builder
public class OrderDto implements Serializable {
    private String id;
    @NotBlank(message = "{order.customer.blank.id}")
    @ValidUUID(groups = {DependencyCheck.class}, value = "user")
    private String customerId;
    @Valid
    @NotNull(message = "{order.address.missing}")
    private AddressDto address;
    @Valid
    @NotNull(message = "{order.card.missing}")
    private CardDto card;
    @Valid
    @NotEmpty(message = "{order.items.empty}")
    private List<ItemDto> items;
}
