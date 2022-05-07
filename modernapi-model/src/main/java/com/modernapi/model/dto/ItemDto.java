package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties
public class ItemDto {
    @NotBlank
    private String id;
    @Positive
    @Min(value = 1L)
    private Integer quantity;
    @Positive
    @Min(value = 0L)
    private Double unitPrice;

    public Double getTotal() {
        return quantity * unitPrice;
    }
}
