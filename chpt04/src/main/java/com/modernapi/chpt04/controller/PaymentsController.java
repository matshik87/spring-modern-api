package com.modernapi.chpt04.controller;

import com.modernapi.model.dto.AuthorizationDto;
import com.modernapi.model.dto.PaymentDto;
import com.modernapi.model.dto.groups.CreationCheck;
import com.modernapi.model.dto.groups.DependencyCheck;
import com.modernapi.model.dto.validation.ValidUUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("payments")
@Validated
public class PaymentsController {
    @PostMapping
    ResponseEntity<AuthorizationDto> authorize(@RequestBody @Validated({CreationCheck.class, DependencyCheck.class})
                                                       PaymentDto paymentDto) {
        throw new NotImplementedException("Not yet dear!");
    }

    @GetMapping
    ResponseEntity<AuthorizationDto> authorize(@RequestParam @ValidUUID("order") String orderId) {
        throw new NotImplementedException("Not yet dear!");
    }
}
