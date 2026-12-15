package com.github.sawafrolov.kafkaexample.purchasing.validation.validator;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.validation.constraint.DiscountLessThanOrEqualCartPrice;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

public class DiscountLessThanOrEqualCartPriceValidator implements ConstraintValidator<DiscountLessThanOrEqualCartPrice, PurchaseCreateRequestDto> {

    @Override
    public boolean isValid(
            PurchaseCreateRequestDto purchaseCreateDto,
            ConstraintValidatorContext context
    ) {
        BigDecimal cartPrice = purchaseCreateDto
                .getCart()
                .stream()
                .map(this::calculateItemPrice)
                .reduce(BigDecimal::add)
                .orElseThrow();
        return cartPrice.compareTo(purchaseCreateDto.getDiscount()) >= 0;
    }

    private BigDecimal calculateItemPrice(PurchaseItemCreateRequestDto itemDto) {
        BigDecimal quantity = new BigDecimal(itemDto.getQuantity());
        return itemDto.getPrice()
                .subtract(itemDto.getDiscount())
                .multiply(quantity);
    }
}
