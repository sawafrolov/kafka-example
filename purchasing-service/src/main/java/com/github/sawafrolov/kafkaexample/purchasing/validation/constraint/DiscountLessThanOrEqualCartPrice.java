package com.github.sawafrolov.kafkaexample.purchasing.validation.constraint;

import com.github.sawafrolov.kafkaexample.purchasing.validation.validator.DiscountLessThanOrEqualCartPriceValidator;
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
@Constraint(validatedBy = DiscountLessThanOrEqualCartPriceValidator.class)
public @interface DiscountLessThanOrEqualCartPrice {

    String message() default "Discount must be less than or equal cart price!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
