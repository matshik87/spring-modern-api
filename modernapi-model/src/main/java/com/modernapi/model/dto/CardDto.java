package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardDto implements Serializable {
    @ValidUUID(groups = {DependencyCheck.class}, value = "card")
    private String id;
    private String cardNumber;
    private String expires;
    private String ccv;
    @ValidUUID(groups = {CreationCheck.class, DependencyCheck.class}, value = "user")
    private String userId;
}
