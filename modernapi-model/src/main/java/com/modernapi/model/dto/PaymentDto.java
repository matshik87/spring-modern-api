package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentDto {
    @ValidUUID(groups = {CreationCheck.class, DependencyCheck.class}, value = "order")
    private String orderId;
    @Valid
    @NotNull(message = "{payment.customer.not-null}")
    private CustomerInfoDto customer;
    @Valid
    @NotNull(message = "{payment.address.not-null}")
    private AddressDto address;
    @Valid
    @NotNull(message = "{payment.card.not-null}")
    private CardDto card;
    private BigDecimal amount;
}
