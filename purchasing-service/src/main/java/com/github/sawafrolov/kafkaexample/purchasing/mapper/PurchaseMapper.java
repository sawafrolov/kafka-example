package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import jakarta.validation.constraints.NotNull;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@Mapper(
        componentModel = "spring",
        uses = PurchaseItemMapper.class
)
public interface PurchaseMapper {

    @Mapping(target = "cartPrice", ignore = true)
    @Mapping(target = "cartDiscount", ignore = true)
    @Mapping(target = "totalDiscount", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    Purchase mapToEntity(@NotNull PurchaseCreateRequestDto dto);

    PurchaseResponseDto mapToResponseDto(@NotNull Purchase entity);

    @AfterMapping
    default void calculateFields(@MappingTarget Purchase purchase) {
        BigDecimal cartPrice = calculateCartPrice(purchase);
        BigDecimal cartDiscount = calculateCartDiscount(purchase);
        BigDecimal totalDiscount = cartDiscount.add(purchase.getDiscount());
        BigDecimal totalPrice = cartPrice.subtract(totalDiscount);

        purchase.setCartPrice(cartPrice);
        purchase.setCartDiscount(cartDiscount);
        purchase.setTotalDiscount(totalDiscount);
        purchase.setTotalPrice(totalPrice);
    }

    private BigDecimal calculateCartPrice(Purchase purchase) {
        return purchase
                .getCart()
                .stream()
                .map(this::calculateCartItemPrice)
                .reduce(BigDecimal::add)
                .orElseThrow();
    }

    private BigDecimal calculateCartDiscount(Purchase purchase) {
        return purchase
                .getCart()
                .stream()
                .map(this::calculateCartItemDiscount)
                .reduce(BigDecimal::add)
                .orElseThrow();
    }

    private BigDecimal calculateCartItemPrice(PurchaseItem purchaseItem) {
        BigDecimal price = purchaseItem.getPrice();
        BigDecimal quantity = new BigDecimal(purchaseItem.getQuantity());
        return price.multiply(quantity);
    }

    private BigDecimal calculateCartItemDiscount(PurchaseItem purchaseItem) {
        BigDecimal discount = purchaseItem.getDiscount();
        BigDecimal quantity = new BigDecimal(purchaseItem.getQuantity());
        return discount.multiply(quantity);
    }
}
