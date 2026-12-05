package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseCreateRequestDto;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItemCreateRequestDto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
public class PurchaseMapperTest {

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Test
    public void shouldMapDtoToEntityWithSingleItem() {
        PurchaseItemCreateRequestDto itemDto = createPurchaseItemCreateRequestDto(3, "100.00", "15.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(itemDto), "20.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEquals(purchaseDto.getDateTime(), result.getDateTime());
        assertEquals(purchaseDto.getDiscount(), result.getDiscount());
        assertEquals(1, result.getCart().size());

        PurchaseItem item = result.getCart().getFirst();
        assertEquals(itemDto.getProductId(), item.getProductId());
        assertEquals(itemDto.getQuantity(), item.getQuantity());
        assertEquals(itemDto.getPrice(), item.getPrice());
        assertEquals(itemDto.getDiscount(), item.getDiscount());
        assertEquals(new BigDecimal("255.00"), item.getTotalPrice());

        assertEquals(new BigDecimal("300.00"), result.getCartPrice());
        assertEquals(new BigDecimal("45.00"), result.getCartDiscount());
        assertEquals(new BigDecimal("65.00"), result.getTotalDiscount());
        assertEquals(new BigDecimal("235.00"), result.getTotalPrice());
    }

    @Test
    public void shouldMapDtoToEntityWithMultipleItems() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEquals(purchaseDto.getDateTime(), result.getDateTime());
        assertEquals(purchaseDto.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItem firstItem = result.getCart().getFirst();
        assertEquals(firstItemDto.getProductId(), firstItem.getProductId());
        assertEquals(firstItemDto.getQuantity(), firstItem.getQuantity());
        assertEquals(firstItemDto.getPrice(), firstItem.getPrice());
        assertEquals(firstItemDto.getDiscount(), firstItem.getDiscount());
        assertEquals(new BigDecimal("180.00"), firstItem.getTotalPrice());

        PurchaseItem secondItem = result.getCart().getLast();
        assertEquals(secondItemDto.getProductId(), secondItem.getProductId());
        assertEquals(secondItemDto.getQuantity(), secondItem.getQuantity());
        assertEquals(secondItemDto.getPrice(), secondItem.getPrice());
        assertEquals(secondItemDto.getDiscount(), secondItem.getDiscount());
        assertEquals(new BigDecimal("135.00"), secondItem.getTotalPrice());

        assertEquals(new BigDecimal("350.00"), result.getCartPrice());
        assertEquals(new BigDecimal("35.00"), result.getCartDiscount());
        assertEquals(new BigDecimal("45.00"), result.getTotalDiscount());
        assertEquals(new BigDecimal("315.00"), result.getTotalPrice());
    }

    @Test
    public void shouldMapDtoToEntityWithoutCustomerId() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        PurchaseCreateRequestDto dto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10.00", false);

        Purchase result = purchaseMapper.mapToEntity(dto);
        assertNull(result.getId());
        assertNull(result.getCustomerId());
        assertEquals(dto.getShopId(), result.getShopId());
        assertEquals(dto.getDateTime(), result.getDateTime());
        assertEquals(dto.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItem firstItem = result.getCart().getFirst();
        assertEquals(firstItemDto.getProductId(), firstItem.getProductId());
        assertEquals(firstItemDto.getQuantity(), firstItem.getQuantity());
        assertEquals(firstItemDto.getPrice(), firstItem.getPrice());
        assertEquals(firstItemDto.getDiscount(), firstItem.getDiscount());
        assertEquals(new BigDecimal("180.00"), firstItem.getTotalPrice());

        PurchaseItem secondItem = result.getCart().getLast();
        assertEquals(secondItemDto.getProductId(), secondItem.getProductId());
        assertEquals(secondItemDto.getQuantity(), secondItem.getQuantity());
        assertEquals(secondItemDto.getPrice(), secondItem.getPrice());
        assertEquals(secondItemDto.getDiscount(), secondItem.getDiscount());
        assertEquals(new BigDecimal("135.00"), secondItem.getTotalPrice());

        assertEquals(new BigDecimal("350.00"), result.getCartPrice());
        assertEquals(new BigDecimal("35.00"), result.getCartDiscount());
        assertEquals(new BigDecimal("45.00"), result.getTotalDiscount());
        assertEquals(new BigDecimal("315.00"), result.getTotalPrice());
    }

    @Test
    public void shouldMapDtoToEntityWithoutDiscounts() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "0.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "0.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "0.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEquals(purchaseDto.getDateTime(), result.getDateTime());
        assertEquals(purchaseDto.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItem firstItem = result.getCart().getFirst();
        assertEquals(firstItemDto.getProductId(), firstItem.getProductId());
        assertEquals(firstItemDto.getQuantity(), firstItem.getQuantity());
        assertEquals(firstItemDto.getPrice(), firstItem.getPrice());
        assertEquals(firstItemDto.getDiscount(), firstItem.getDiscount());
        assertEquals(new BigDecimal("200.00"), firstItem.getTotalPrice());

        PurchaseItem secondItem = result.getCart().getLast();
        assertEquals(secondItemDto.getProductId(), secondItem.getProductId());
        assertEquals(secondItemDto.getQuantity(), secondItem.getQuantity());
        assertEquals(secondItemDto.getPrice(), secondItem.getPrice());
        assertEquals(secondItemDto.getDiscount(), secondItem.getDiscount());
        assertEquals(new BigDecimal("150.00"), secondItem.getTotalPrice());

        assertEquals(new BigDecimal("350.00"), result.getCartPrice());
        assertEquals(new BigDecimal("0.00"), result.getCartDiscount());
        assertEquals(new BigDecimal("0.00"), result.getTotalDiscount());
        assertEquals(new BigDecimal("350.00"), result.getTotalPrice());
    }

//    @Test
//    void shouldMapEntityToResponseDto() {
//        Purchase entity = createEntity(
//                "150.00",
//                "15.00",
//                "25.00",
//                "125.00"
//        );
//
//        PurchaseResponseDto result =
//                mapper.mapToResponseDto(entity);
//
//        assertEquals(entity.getId(), result.getId());
//        assertEquals(entity.getCustomerId(), result.getCustomerId());
//        assertEquals(entity.getShopId(), result.getShopId());
//        assertEquals(entity.getDateTime(), result.getDateTime());
//        assertEquals(entity.getDiscount(), result.getDiscount());
//
//        assertEquals(entity.getCartPrice(), result.getCartPrice());
//        assertEquals(entity.getCartDiscount(), result.getCartDiscount());
//        assertEquals(entity.getTotalDiscount(), result.getTotalDiscount());
//        assertEquals(entity.getTotalPrice(), result.getTotalPrice());
//
//        assertEquals(entity.getCart().size(), result.getCart().size());
//
//        assertEquals(
//                entity.getCart().getFirst().getProductId(),
//                result.getCart().getFirst().getProductId()
//        );
//        assertEquals(
//                entity.getCart().getFirst().getQuantity(),
//                result.getCart().getFirst().getQuantity()
//        );
//        assertEquals(
//                entity.getCart().getFirst().getPrice(),
//                result.getCart().getFirst().getPrice()
//        );
//        assertEquals(
//                entity.getCart().getFirst().getDiscount(),
//                result.getCart().getFirst().getDiscount()
//        );
//        assertEquals(
//                entity.getCart().getFirst().getTotalPrice(),
//                result.getCart().getFirst().getTotalPrice()
//        );
//    }
}
