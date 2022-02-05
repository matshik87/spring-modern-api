package com.modernapi.model.dto.validation.impl;

import com.modernapi.model.dto.validation.ValidUUID;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import static java.util.UUID.fromString;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class UUIDValidation implements ConstraintValidator<ValidUUID, String> {
    private ValidUUID annotation;

    @Override
    public void initialize(ValidUUID constraintAnnotation) {
        this.annotation = constraintAnnotation;
    }

    @Override
    public boolean isValid(String uuid, ConstraintValidatorContext context) {
        boolean isValid = true;

        if (isBlank(uuid)) {
            isValid = false;
        } else if (!hasValidFormat(uuid)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(annotation.invalidIdentifier()).addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

    private boolean hasValidFormat(String uuid) {
        try {
            fromString(uuid);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
