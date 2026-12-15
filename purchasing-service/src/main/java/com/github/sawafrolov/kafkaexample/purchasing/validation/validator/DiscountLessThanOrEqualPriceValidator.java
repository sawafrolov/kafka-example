package com.github.sawafrolov.kafkaexample.purchasing.validation.validator;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.validation.constraint.DiscountLessThanOrEqualPrice;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DiscountLessThanOrEqualPriceValidator implements ConstraintValidator<DiscountLessThanOrEqualPrice, PurchaseItemCreateRequestDto> {

    @Override
    public boolean isValid(
            PurchaseItemCreateRequestDto purchaseItemCreateDto,
            ConstraintValidatorContext context
    ) {
        return purchaseItemCreateDto
                .getPrice()
                .compareTo(purchaseItemCreateDto.getDiscount()) >= 0;
    }
}
