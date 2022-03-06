package com.modernapi.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class CardDto implements Serializable {
    private String id;
    private String cardNumber;
    private String expires;
    private String ccv;
    @ValidUUID(groups = {CreationCheck.class}, value = "user")
    private String userId;
}
