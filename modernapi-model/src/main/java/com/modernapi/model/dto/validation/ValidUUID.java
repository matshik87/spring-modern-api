package com.modernapi.model.dto.validation;

import com.modernapi.model.dto.validation.impl.UUIDValidation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Constraint(validatedBy = UUIDValidation.class)
public @interface ValidUUID {
    String message() default "'{value}' identifier must be provided";

    String invalidIdentifier() default "Identifier is not valid UUID resource for '{value}'";

    String value() default "unknown";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
