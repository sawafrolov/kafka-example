package com.github.sawafrolov.kafkaexample.purchasing.validation.constraint;

import com.github.sawafrolov.kafkaexample.purchasing.validation.validator.DiscountLessThanOrEqualPriceValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DiscountLessThanOrEqualPriceValidator.class)
public @interface DiscountLessThanOrEqualPrice {

    String message() default "Discount must be less than or equal item price!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
