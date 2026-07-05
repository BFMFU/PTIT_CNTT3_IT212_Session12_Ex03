package com.abcbank.ekyc.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = CitizenIdValidator.class)
@Target({ ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface CitizenId {
    
    String message() default "Số CCCD không hợp lệ. Vui lòng nhập đúng 12 chữ số.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
