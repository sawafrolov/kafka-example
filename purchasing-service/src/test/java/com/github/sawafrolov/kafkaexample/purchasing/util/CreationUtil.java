package com.github.sawafrolov.kafkaexample.purchasing.util;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class CreationUtil {

    public static PurchaseItem createPurchaseItem(
            int quantity,
            String price,
            String discount,
            String totalPrice
    ) {
        PurchaseItem purchaseItem = new PurchaseItem();
        purchaseItem.setProductId(UUID.randomUUID());
        purchaseItem.setQuantity(quantity);
        purchaseItem.setPrice(new BigDecimal(price));
        purchaseItem.setDiscount(new BigDecimal(discount));
        purchaseItem.setTotalPrice(new BigDecimal(totalPrice));
        return purchaseItem;
    }

    public static Purchase createPurchase(
            List<PurchaseItem> cart,
            String cartPrice,
            String cartDiscount,
            String discount,
            String totalDiscount,
            String totalPrice,
            boolean isCustomerPresent
            ) {
        Purchase purchase = new Purchase();
        if (isCustomerPresent) {
            purchase.setCustomerId(UUID.randomUUID());
        }

        purchase.setId(UUID.randomUUID());
        purchase.setShopId(UUID.randomUUID());
        purchase.setDateTime(LocalDateTime.now());
        purchase.setCart(List.copyOf(cart));
        purchase.setCartPrice(new BigDecimal(cartPrice));
        purchase.setCartDiscount(new BigDecimal(cartDiscount));
        purchase.setDiscount(new BigDecimal(discount));
        purchase.setTotalDiscount(new BigDecimal(totalDiscount));
        purchase.setTotalPrice(new BigDecimal(totalPrice));
        return purchase;
    }

    public static PurchaseItemCreateRequestDto createPurchaseItemCreateRequestDto(
            int quantity,
            String price,
            String discount
    ) {
        return PurchaseItemCreateRequestDto
                .builder()
                .productId(UUID.randomUUID())
                .quantity(quantity)
                .price(new BigDecimal(price))
                .discount(new BigDecimal(discount))
                .build();
    }

    public static PurchaseCreateRequestDto createPurchaseCreateRequestDto(
            List<PurchaseItemCreateRequestDto> cart,
            String discount,
            boolean isCustomerPresent
    ) {
        UUID customerId = isCustomerPresent ? UUID.randomUUID() : null;
        return PurchaseCreateRequestDto
                .builder()
                .customerId(customerId)
                .shopId(UUID.randomUUID())
                .dateTime(LocalDateTime.now())
                .cart(List.copyOf(cart))
                .discount(new BigDecimal(discount))
                .build();
    }
}
