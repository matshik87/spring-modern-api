package com.modernapi.model.dto.validation;

import com.modernapi.model.dto.groups.CreationCheck;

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
@Constraint(validatedBy = ValidateUserId.class)
public @interface ValidUserId {
    String message() default "User id must be provided on resource creation";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
