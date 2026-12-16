package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import com.github.sawafrolov.kafkaexample.purchasing.exception.EmptyMethodParameterException;
import com.github.sawafrolov.kafkaexample.purchasing.exception.NullMethodParameterException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItem;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItemCreateRequestDto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class PurchaseItemMapperTest {

    @Autowired
    private PurchaseItemMapper purchaseItemMapper;

    @Test
    public void mapToEntity_shouldThrowsException_whenRequestDtoIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseItemMapper.mapToEntity(null)
        );
    }

    @Test
    public void mapToEntity_shouldReturnCorrectPurchaseItem_whenRequestDtoIsCorrect() {
        PurchaseItemCreateRequestDto dto = createPurchaseItemCreateRequestDto(3, "100.00", "15.00");
        PurchaseItem result = purchaseItemMapper.mapToEntity(dto);
        assertEquals(dto.getProductId(), result.getProductId());
        assertEquals(dto.getQuantity(), result.getQuantity());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getDiscount(), result.getDiscount());
        assertEquals(new BigDecimal("255.00"), result.getTotalPrice());
    }

    @Test
    public void mapToEntity_shouldReturnCorrectPurchaseItem_whenRequestDtoIsCorrectWithoutDiscount() {
        PurchaseItemCreateRequestDto dto = createPurchaseItemCreateRequestDto(2, "50.00", "0.00");
        PurchaseItem result = purchaseItemMapper.mapToEntity(dto);
        assertEquals(dto.getProductId(), result.getProductId());
        assertEquals(dto.getQuantity(), result.getQuantity());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getDiscount(), result.getDiscount());
        assertEquals(new BigDecimal("100.00"), result.getTotalPrice());
    }

    @Test
    public void mapToEntityList_shouldThrowsException_whenRequestDtoListIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseItemMapper.mapToEntityList(null)
        );
    }

    @Test
    public void mapToEntityList_shouldThrowsException_whenRequestDtoListIsEmpty() {
        assertThrows(
                EmptyMethodParameterException.class,
                () -> purchaseItemMapper.mapToEntityList(List.of())
        );
    }

    @Test
    public void mapToEntityList_shouldReturnCorrectPurchaseItemList_whenRequestDtoListIsCorrect() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        List<PurchaseItemCreateRequestDto> itemDtoList = List.of(firstItemDto, secondItemDto);

        List<PurchaseItem> result = purchaseItemMapper.mapToEntityList(itemDtoList);
        assertEquals(2, result.size());

        PurchaseItem firstItem = result.getFirst();
        assertEquals(firstItemDto.getProductId(), firstItem.getProductId());
        assertEquals(firstItemDto.getQuantity(), firstItem.getQuantity());
        assertEquals(firstItemDto.getPrice(), firstItem.getPrice());
        assertEquals(firstItemDto.getDiscount(), firstItem.getDiscount());
        assertEquals(new BigDecimal("180.00"), firstItem.getTotalPrice());

        PurchaseItem secondItem = result.getLast();
        assertEquals(secondItemDto.getProductId(), secondItem.getProductId());
        assertEquals(secondItemDto.getQuantity(), secondItem.getQuantity());
        assertEquals(secondItemDto.getPrice(), secondItem.getPrice());
        assertEquals(secondItemDto.getDiscount(), secondItem.getDiscount());
        assertEquals(new BigDecimal("135.00"), secondItem.getTotalPrice());
    }

    @Test
    public void mapToResponseDto_shouldThrowsException_whenPurchaseItemIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseItemMapper.mapToResponseDto(null)
        );
    }

    @Test
    public void mapToResponseDto_shouldReturnCorrectResponseDto_whenPurchaseItemIsCorrect() {
        PurchaseItem item = createPurchaseItem(2, "100.00", "10.00", "180.00");
        PurchaseItemResponseDto result = purchaseItemMapper.mapToResponseDto(item);
        assertEquals(item.getProductId(), result.getProductId());
        assertEquals(item.getQuantity(), result.getQuantity());
        assertEquals(item.getPrice(), result.getPrice());
        assertEquals(item.getDiscount(), result.getDiscount());
        assertEquals(item.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    public void mapToResponseDto_shouldReturnCorrectResponseDto_whenPurchaseItemIsCorrectWithoutDiscount() {
        PurchaseItem item = createPurchaseItem(2, "100.00", "0.00", "200.00");
        PurchaseItemResponseDto result = purchaseItemMapper.mapToResponseDto(item);
        assertEquals(item.getProductId(), result.getProductId());
        assertEquals(item.getQuantity(), result.getQuantity());
        assertEquals(item.getPrice(), result.getPrice());
        assertEquals(item.getDiscount(), result.getDiscount());
        assertEquals(item.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    public void mapToResponseDtoList_shouldThrowsException_whenPurchaseItemListIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseItemMapper.mapToResponseDtoList(null)
        );
    }

    @Test
    public void mapToResponseDtoList_shouldThrowsException_whenPurchaseItemListIsEmpty() {
        assertThrows(
                EmptyMethodParameterException.class,
                () -> purchaseItemMapper.mapToResponseDtoList(List.of())
        );
    }

    @Test
    public void mapToResponseDtoList_shouldReturnCorrectResponseDtoList_whenPurchaseItemListIsCorrect() {
        PurchaseItem firstItem = createPurchaseItem(2, "100.00", "10.00", "180.00");
        PurchaseItem secondItem = createPurchaseItem(3, "50.00", "5.00", "135.00");
        List<PurchaseItem> itemList = List.of(firstItem, secondItem);

        List<PurchaseItemResponseDto> result = purchaseItemMapper.mapToResponseDtoList(itemList);
        assertEquals(2, result.size());

        PurchaseItemResponseDto firstDto = result.getFirst();
        assertEquals(firstItem.getProductId(), firstDto.getProductId());
        assertEquals(firstItem.getQuantity(), firstDto.getQuantity());
        assertEquals(firstItem.getPrice(), firstDto.getPrice());
        assertEquals(firstItem.getDiscount(), firstDto.getDiscount());
        assertEquals(firstItem.getTotalPrice(), firstDto.getTotalPrice());

        PurchaseItemResponseDto secondDto = result.getLast();
        assertEquals(secondItem.getProductId(), secondDto.getProductId());
        assertEquals(secondItem.getQuantity(), secondDto.getQuantity());
        assertEquals(secondItem.getPrice(), secondDto.getPrice());
        assertEquals(secondItem.getDiscount(), secondDto.getDiscount());
        assertEquals(secondItem.getTotalPrice(), secondDto.getTotalPrice());
    }
}
