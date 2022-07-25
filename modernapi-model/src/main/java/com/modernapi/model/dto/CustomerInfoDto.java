package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerInfoDto {
    @NotBlank(message = "{customer.first-name.not-blank}")
    private String firstName;
    @NotBlank(message = "{customer.last-name.not-blank}")
    private String lastName;
}
