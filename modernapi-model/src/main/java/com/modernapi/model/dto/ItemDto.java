package com.modernapi.model.dto;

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
public class ItemDto {
    @NotBlank
    private String id;
    @Positive
    @Min(value = 1L)
    private Integer quantity;
    @Positive
    @Min(value = 0L)
    private Double unitPrice;
}
