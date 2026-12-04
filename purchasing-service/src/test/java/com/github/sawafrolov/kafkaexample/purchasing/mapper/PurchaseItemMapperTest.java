package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PurchaseItemMapperTest {

    private final PurchaseItemMapper mapper = Mappers.getMapper(PurchaseItemMapper.class);

    @Test
    void shouldMapDtoToEntityAndCalculateTotalPrice() {
        PurchaseItemCreateRequestDto dto = createDto(
                3, "100.00", "15.00"
        );

        PurchaseItem result = mapper.mapToEntityList(dto);
        assertEquals(dto.getProductId(), result.getProductId());
        assertEquals(dto.getQuantity(), result.getQuantity());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getDiscount(), result.getDiscount());
        assertEquals(new BigDecimal("255.00"), result.getTotalPrice());
    }

    @Test
    void shouldCalculateTotalPriceWithoutDiscount() {
        PurchaseItemCreateRequestDto dto = createDto(
                2, "50.00", "0.00"
        );

        PurchaseItem result = mapper.mapToEntityList(dto);
        assertEquals(dto.getProductId(), result.getProductId());
        assertEquals(dto.getQuantity(), result.getQuantity());
        assertEquals(dto.getPrice(), result.getPrice());
        assertEquals(dto.getDiscount(), result.getDiscount());
        assertEquals(new BigDecimal("100.00"), result.getTotalPrice());
    }

    @Test
    void shouldMapListOfDtosToEntities() {
        PurchaseItemCreateRequestDto firstDto = createDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondDto = createDto(3, "50.00", "5.00");
        List<PurchaseItemCreateRequestDto> dtoList = List.of(firstDto, secondDto);

        List<PurchaseItem> result = mapper.mapToEntityList(dtoList);
        assertEquals(2, result.size());

        PurchaseItem first = result.getFirst();
        assertEquals(firstDto.getProductId(), first.getProductId());
        assertEquals(firstDto.getQuantity(), first.getQuantity());
        assertEquals(firstDto.getPrice(), first.getPrice());
        assertEquals(firstDto.getDiscount(), first.getDiscount());
        assertEquals(new BigDecimal("180.00"), first.getTotalPrice());

        PurchaseItem second = result.getLast();
        assertEquals(secondDto.getProductId(), second.getProductId());
        assertEquals(secondDto.getQuantity(), second.getQuantity());
        assertEquals(secondDto.getPrice(), second.getPrice());
        assertEquals(secondDto.getDiscount(), second.getDiscount());
        assertEquals(new BigDecimal("135.00"), second.getTotalPrice());
    }

    @Test
    void shouldMapEntityToResponseDto() {
        PurchaseItem entity = createEntity(
                2, "100.00", "10.00", "180.00"
        );

        PurchaseItemResponseDto result = mapper.mapToResponseDto(entity);
        assertEquals(entity.getProductId(), result.getProductId());
        assertEquals(entity.getQuantity(), result.getQuantity());
        assertEquals(entity.getPrice(), result.getPrice());
        assertEquals(entity.getDiscount(), result.getDiscount());
        assertEquals(entity.getTotalPrice(), result.getTotalPrice());
    }

    @Test
    void shouldMapListOfEntitiesToResponseDtos() {
        PurchaseItem firstEntity = createEntity(2, "100.00", "10.00", "180.00");
        PurchaseItem secondEntity = createEntity(3, "50.00", "5.00", "135.00");
        List<PurchaseItem> entityList = List.of(firstEntity, secondEntity);

        List<PurchaseItemResponseDto> result = mapper.mapToResponseDtoList(entityList);
        assertEquals(2, result.size());

        PurchaseItemResponseDto first = result.getFirst();
        assertEquals(firstEntity.getProductId(), first.getProductId());
        assertEquals(firstEntity.getQuantity(), first.getQuantity());
        assertEquals(firstEntity.getPrice(), first.getPrice());
        assertEquals(firstEntity.getDiscount(), first.getDiscount());
        assertEquals(firstEntity.getTotalPrice(), first.getTotalPrice());

        PurchaseItemResponseDto second = result.getLast();
        assertEquals(secondEntity.getProductId(), second.getProductId());
        assertEquals(secondEntity.getQuantity(), second.getQuantity());
        assertEquals(secondEntity.getPrice(), second.getPrice());
        assertEquals(secondEntity.getDiscount(), second.getDiscount());
        assertEquals(secondEntity.getTotalPrice(), second.getTotalPrice());
    }

    private PurchaseItemCreateRequestDto createDto(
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

    private PurchaseItem createEntity(
            int quantity,
            String price,
            String discount,
            String totalPrice
    ) {
        PurchaseItem entity = new PurchaseItem();
        entity.setProductId(UUID.randomUUID());
        entity.setQuantity(quantity);
        entity.setPrice(new BigDecimal(price));
        entity.setDiscount(new BigDecimal(discount));
        entity.setTotalPrice(new BigDecimal(totalPrice));
        return entity;
    }
}
