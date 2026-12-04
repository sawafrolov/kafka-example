package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Mapper(
        componentModel = "spring",
        uses = PurchaseItemMapper.class
)
public interface PurchaseMapper {

    @Mapping(target = "cartPrice", ignore = true)
    @Mapping(target = "cartDiscount", ignore = true)
    @Mapping(target = "totalDiscount", ignore = true)
    @Mapping(target = "totalDiscountPercent", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    Purchase mapToEntity(PurchaseCreateRequestDto dto);

    PurchaseResponseDto mapToResponseDto(Purchase entity);

    @AfterMapping
    default void calculateFields(@MappingTarget Purchase purchase) {
        BigDecimal cartPrice = calculateCartPrice(purchase);
        BigDecimal cartDiscount = calculateCartDiscount(purchase);
        BigDecimal totalDiscount = cartDiscount.add(purchase.getDiscount());
        BigDecimal totalDiscountPercent = calculateTotalDiscountPercent(cartPrice, cartDiscount);
        BigDecimal totalPrice = cartPrice.subtract(totalDiscount);

        purchase.setCartPrice(cartPrice);
        purchase.setCartDiscount(cartDiscount);
        purchase.setTotalDiscount(totalDiscount);
        purchase.setTotalDiscountPercent(totalDiscountPercent);
        purchase.setTotalPrice(totalPrice);
    }

    private BigDecimal calculateCartPrice(Purchase purchase) {
        return purchase
                .getCart()
                .stream()
                .map(PurchaseItem::getPrice)
                .reduce(BigDecimal::add)
                .orElseThrow();
    }

    private BigDecimal calculateCartDiscount(Purchase purchase) {
        return purchase
                .getCart()
                .stream()
                .map(PurchaseItem::getDiscount)
                .reduce(BigDecimal::add)
                .orElseThrow();
    }

    private BigDecimal calculateTotalDiscountPercent(BigDecimal cartPrice, BigDecimal totalDiscount) {
        return totalDiscount
                .multiply(new BigDecimal(100))
                .divide(cartPrice, RoundingMode.FLOOR);
    }
}
