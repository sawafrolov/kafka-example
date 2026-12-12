package com.github.sawafrolov.kafkaexample.purchasing.util;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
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
        return PurchaseItem
                .builder()
                .purchase(null)
                .productId(UUID.randomUUID())
                .quantity(quantity)
                .price(new BigDecimal(price))
                .discount(new BigDecimal(discount))
                .totalPrice(new BigDecimal(totalPrice))
                .build();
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
        Purchase purchase = Purchase
                .builder()
                .customerId(createCustomerId(isCustomerPresent))
                .shopId(UUID.randomUUID())
                .dateTime(LocalDateTime.now())
                .cart(List.copyOf(cart))
                .cartPrice(new BigDecimal(cartPrice))
                .cartDiscount(new BigDecimal(cartDiscount))
                .discount(new BigDecimal(discount))
                .totalDiscount(new BigDecimal(totalDiscount))
                .totalPrice(new BigDecimal(totalPrice))
                .build();

        purchase.getCart().forEach(item -> item.setPurchase(purchase));
        return purchase;
    }

    public static Purchase createPurchaseWithMultipleItems() {
        PurchaseItem firstItem = createPurchaseItem(2, "100.00", "10.00", "180.00");
        PurchaseItem secondItem = createPurchaseItem(3, "50.00", "5.00", "135.00");
        return createPurchase(
                List.of(firstItem, secondItem),
                "350.00",
                "35.00",
                "10.00",
                "45.00",
                "305.00",
                true
        );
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
        return PurchaseCreateRequestDto
                .builder()
                .customerId(createCustomerId(isCustomerPresent))
                .shopId(UUID.randomUUID())
                .dateTime(LocalDateTime.now())
                .cart(List.copyOf(cart))
                .discount(new BigDecimal(discount))
                .build();
    }

    public static PurchaseCreateRequestDto createPurchaseCreateRequestDtoWithMultipleItems() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        return createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10", true);
    }

    public static PurchaseItemResponseDto createPurchaseItemResponseDto(
            int quantity,
            String price,
            String discount,
            String totalPrice
    ) {
        return PurchaseItemResponseDto
                .builder()
                .productId(UUID.randomUUID())
                .quantity(quantity)
                .price(new BigDecimal(price))
                .discount(new BigDecimal(discount))
                .totalPrice(new BigDecimal(totalPrice))
                .build();
    }

    public static PurchaseResponseDto createPurchaseResponseDto(
            List<PurchaseItemResponseDto> cart,
            String cartPrice,
            String cartDiscount,
            String discount,
            String totalDiscount,
            String totalPrice,
            boolean isCustomerPresent
    ) {
        return PurchaseResponseDto
                .builder()
                .customerId(createCustomerId(isCustomerPresent))
                .shopId(UUID.randomUUID())
                .dateTime(LocalDateTime.now())
                .cart(List.copyOf(cart))
                .cartPrice(new BigDecimal(cartPrice))
                .cartDiscount(new BigDecimal(cartDiscount))
                .discount(new BigDecimal(discount))
                .totalDiscount(new BigDecimal(totalDiscount))
                .totalPrice(new BigDecimal(totalPrice))
                .build();
    }

    public static PurchaseResponseDto createPurchaseResponseDtoWithMultipleItems() {
        PurchaseItemResponseDto firstItemDto = createPurchaseItemResponseDto(2, "100.00", "10.00", "180.00");
        PurchaseItemResponseDto secondItemDto = createPurchaseItemResponseDto(3, "50.00", "5.00", "135.00");
        return createPurchaseResponseDto(
                List.of(firstItemDto, secondItemDto),
                "350.00",
                "35.00",
                "10.00",
                "45.00",
                "305.00",
                true
        );
    }

    private static UUID createCustomerId(boolean isCustomerPresent) {
        return isCustomerPresent ? UUID.randomUUID() : null;
    }
}
