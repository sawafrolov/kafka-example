package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import com.github.sawafrolov.kafkaexample.purchasing.exception.EmptyMethodParameterException;
import com.github.sawafrolov.kafkaexample.purchasing.exception.EmptyPurchaseCartException;
import com.github.sawafrolov.kafkaexample.purchasing.exception.NullMethodParameterException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static com.github.sawafrolov.kafkaexample.purchasing.util.AssertionUtil.assertEqualsForLocalDateTime;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchase;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseCreateRequestDto;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItem;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItemCreateRequestDto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class PurchaseMapperTest {

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Test
    public void mapToEntity_shouldThrowsException_whenRequestDtoIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseMapper.mapToEntity(null)
        );
    }

    @Test
    public void mapToEntity_shouldThrowsException_whenRequestDtoCartIsEmpty() {
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(), "0.00", true);
        assertThrows(
                EmptyPurchaseCartException.class,
                () -> purchaseMapper.mapToEntity(purchaseDto)
        );
    }

    @Test
    public void mapToEntity_shouldReturnCorrectPurchase_whenRequestDtoCartHasSingleItem() {
        PurchaseItemCreateRequestDto itemDto = createPurchaseItemCreateRequestDto(3, "100.00", "15.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(itemDto), "20.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchaseDto.getDateTime(), result.getDateTime());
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
    public void mapToEntity_shouldReturnCorrectPurchase_whenRequestDtoCartHasMultipleItems() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchaseDto.getDateTime(), result.getDateTime());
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
        assertEquals(new BigDecimal("305.00"), result.getTotalPrice());
    }

    @Test
    public void mapToEntity_shouldReturnCorrectPurchase_whenRequestDtoNotContainsCustomerId() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        PurchaseCreateRequestDto dto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10.00", false);

        Purchase result = purchaseMapper.mapToEntity(dto);
        assertNull(result.getId());
        assertNull(result.getCustomerId());
        assertEquals(dto.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(dto.getDateTime(), result.getDateTime());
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
        assertEquals(new BigDecimal("305.00"), result.getTotalPrice());
    }

    @Test
    public void mapToEntity_shouldReturnCorrectPurchase_whenRequestDtoWithoutDiscounts() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "0.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "0.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "0.00", true);

        Purchase result = purchaseMapper.mapToEntity(purchaseDto);
        assertNull(result.getId());
        assertNotNull(result.getCustomerId());
        assertEquals(purchaseDto.getCustomerId(), result.getCustomerId());
        assertEquals(purchaseDto.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchaseDto.getDateTime(), result.getDateTime());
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

    @Test
    public void mapToResponseDto_shouldThrowsException_whenPurchaseIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseMapper.mapToResponseDto(null)
        );
    }

    @Test
    public void mapToResponseDto_shouldThrowsException_whenPurchaseCartIsEmpty() {
        Purchase purchase = createPurchase(
                List.of(),
                "0.00",
                "0.00",
                "0.00",
                "0.00",
                "0.00",
                true);

        assertThrows(
                EmptyMethodParameterException.class,
                () -> purchaseMapper.mapToResponseDto(purchase)
        );
    }

    @Test
    public void mapToResponseDto_shouldReturnCorrectResponseDto_whenPurchaseCartHasSingleItem() {
        PurchaseItem item = createPurchaseItem(2, "100.00", "10.00", "180.00");
        Purchase purchase = createPurchase(
                List.of(item),
                "200.00",
                "20.00",
                "5.00",
                "25.00",
                "175.00",
                true
        );
        purchase.setId(UUID.randomUUID());

        PurchaseResponseDto result = purchaseMapper.mapToResponseDto(purchase);
        assertEquals(purchase.getId(), result.getId());
        assertEquals(purchase.getCustomerId(), result.getCustomerId());
        assertEquals(purchase.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchase.getDateTime(), result.getDateTime());
        assertEquals(purchase.getDiscount(), result.getDiscount());
        assertEquals(1, result.getCart().size());

        PurchaseItemResponseDto dto = result.getCart().getFirst();
        assertEquals(item.getProductId(), dto.getProductId());
        assertEquals(item.getQuantity(), dto.getQuantity());
        assertEquals(item.getPrice(), dto.getPrice());
        assertEquals(item.getDiscount(), dto.getDiscount());
        assertEquals(item.getTotalPrice(), dto.getTotalPrice());

        assertEquals(purchase.getCartPrice(), result.getCartPrice());
        assertEquals(purchase.getCartDiscount(), result.getCartDiscount());
        assertEquals(purchase.getTotalDiscount(), result.getTotalDiscount());
        assertEquals(purchase.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    public void shouldMapEntityToResponseDtoWithMultipleItems() {
        PurchaseItem firstItem = createPurchaseItem(2, "100.00", "10.00", "180.00");
        PurchaseItem secondItem = createPurchaseItem(3, "50.00", "5.00", "135.00");
        Purchase purchase = createPurchase(
                List.of(firstItem, secondItem),
                "350.00",
                "35.00",
                "10.00",
                "45.00",
                "305.00",
                true
        );
        purchase.setId(UUID.randomUUID());

        PurchaseResponseDto result = purchaseMapper.mapToResponseDto(purchase);
        assertEquals(purchase.getId(), result.getId());
        assertEquals(purchase.getCustomerId(), result.getCustomerId());
        assertEquals(purchase.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchase.getDateTime(), result.getDateTime());
        assertEquals(purchase.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItemResponseDto firstDto = result.getCart().getFirst();
        assertEquals(firstItem.getProductId(), firstDto.getProductId());
        assertEquals(firstItem.getQuantity(), firstDto.getQuantity());
        assertEquals(firstItem.getPrice(), firstDto.getPrice());
        assertEquals(firstItem.getDiscount(), firstDto.getDiscount());
        assertEquals(firstItem.getTotalPrice(), firstDto.getTotalPrice());

        PurchaseItemResponseDto secondDto = result.getCart().getLast();
        assertEquals(secondItem.getProductId(), secondDto.getProductId());
        assertEquals(secondItem.getQuantity(), secondDto.getQuantity());
        assertEquals(secondItem.getPrice(), secondDto.getPrice());
        assertEquals(secondItem.getDiscount(), secondDto.getDiscount());
        assertEquals(secondItem.getTotalPrice(), secondDto.getTotalPrice());

        assertEquals(purchase.getCartPrice(), result.getCartPrice());
        assertEquals(purchase.getCartDiscount(), result.getCartDiscount());
        assertEquals(purchase.getTotalDiscount(), result.getTotalDiscount());
        assertEquals(purchase.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    public void mapToResponseDto_shouldReturnCorrectResponseDto_whenPurchaseCartHasMultipleItemsWithoutCustomerId() {
        PurchaseItem firstItem = createPurchaseItem(2, "100.00", "10.00", "180.00");
        PurchaseItem secondItem = createPurchaseItem(3, "50.00", "5.00", "135.00");
        Purchase purchase = createPurchase(
                List.of(firstItem, secondItem),
                "350.00",
                "35.00",
                "10.00",
                "45.00",
                "305.00",
                false
        );
        purchase.setId(UUID.randomUUID());

        PurchaseResponseDto result = purchaseMapper.mapToResponseDto(purchase);
        assertNull(purchase.getCustomerId());
        assertEquals(purchase.getId(), result.getId());
        assertEquals(purchase.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchase.getDateTime(), result.getDateTime());
        assertEquals(purchase.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItemResponseDto firstDto = result.getCart().getFirst();
        assertEquals(firstItem.getProductId(), firstDto.getProductId());
        assertEquals(firstItem.getQuantity(), firstDto.getQuantity());
        assertEquals(firstItem.getPrice(), firstDto.getPrice());
        assertEquals(firstItem.getDiscount(), firstDto.getDiscount());
        assertEquals(firstItem.getTotalPrice(), firstDto.getTotalPrice());

        PurchaseItemResponseDto secondDto = result.getCart().getLast();
        assertEquals(secondItem.getProductId(), secondDto.getProductId());
        assertEquals(secondItem.getQuantity(), secondDto.getQuantity());
        assertEquals(secondItem.getPrice(), secondDto.getPrice());
        assertEquals(secondItem.getDiscount(), secondDto.getDiscount());
        assertEquals(secondItem.getTotalPrice(), secondDto.getTotalPrice());

        assertEquals(purchase.getCartPrice(), result.getCartPrice());
        assertEquals(purchase.getCartDiscount(), result.getCartDiscount());
        assertEquals(purchase.getTotalDiscount(), result.getTotalDiscount());
        assertEquals(purchase.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    public void mapToResponseDto_shouldReturnCorrectResponseDto_whenPurchaseCartHasMultipleItemsWithoutDiscounts() {
        PurchaseItem firstItem = createPurchaseItem(2, "100.00", "0.00", "200.00");
        PurchaseItem secondItem = createPurchaseItem(3, "50.00", "0.00", "150.00");
        Purchase purchase = createPurchase(
                List.of(firstItem, secondItem),
                "350.00",
                "0.00",
                "0.00",
                "0.00",
                "350.00",
                true
        );
        purchase.setId(UUID.randomUUID());

        PurchaseResponseDto result = purchaseMapper.mapToResponseDto(purchase);
        assertEquals(purchase.getId(), result.getId());
        assertEquals(purchase.getCustomerId(), result.getCustomerId());
        assertEquals(purchase.getShopId(), result.getShopId());
        assertEqualsForLocalDateTime(purchase.getDateTime(), result.getDateTime());
        assertEquals(purchase.getDiscount(), result.getDiscount());
        assertEquals(2, result.getCart().size());

        PurchaseItemResponseDto firstDto = result.getCart().getFirst();
        assertEquals(firstItem.getProductId(), firstDto.getProductId());
        assertEquals(firstItem.getQuantity(), firstDto.getQuantity());
        assertEquals(firstItem.getPrice(), firstDto.getPrice());
        assertEquals(firstItem.getDiscount(), firstDto.getDiscount());
        assertEquals(firstItem.getTotalPrice(), firstDto.getTotalPrice());

        PurchaseItemResponseDto secondDto = result.getCart().getLast();
        assertEquals(secondItem.getProductId(), secondDto.getProductId());
        assertEquals(secondItem.getQuantity(), secondDto.getQuantity());
        assertEquals(secondItem.getPrice(), secondDto.getPrice());
        assertEquals(secondItem.getDiscount(), secondDto.getDiscount());
        assertEquals(secondItem.getTotalPrice(), secondDto.getTotalPrice());

        assertEquals(purchase.getCartPrice(), result.getCartPrice());
        assertEquals(purchase.getCartDiscount(), result.getCartDiscount());
        assertEquals(purchase.getTotalDiscount(), result.getTotalDiscount());
        assertEquals(purchase.getTotalPrice(), result.getTotalPrice());
    }
}
