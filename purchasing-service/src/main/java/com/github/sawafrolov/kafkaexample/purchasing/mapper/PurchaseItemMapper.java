package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import com.github.sawafrolov.kafkaexample.purchasing.exception.EmptyMethodParameterException;
import com.github.sawafrolov.kafkaexample.purchasing.exception.NullMethodParameterException;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PurchaseItemMapper {

    @Mapping(target = "purchase", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    PurchaseItem mapToEntityInternal(PurchaseItemCreateRequestDto dto);

    List<PurchaseItem> mapToEntityListInternal(List<PurchaseItemCreateRequestDto> dtoList);

    PurchaseItemResponseDto mapToResponseDtoInternal(PurchaseItem entity);

    List<PurchaseItemResponseDto> mapToResponseDtoListInternal(List<PurchaseItem> entityList);

    @Named("mapToEntity")
    default PurchaseItem mapToEntity(PurchaseItemCreateRequestDto dto) {
        if (dto == null) {
            throw new NullMethodParameterException("PurchaseItemMapper", "mapToEntity", "dto");
        }
        return mapToEntityInternal(dto);
    }

    @Named("mapToEntityList")
    default List<PurchaseItem> mapToEntityList(List<PurchaseItemCreateRequestDto> dtoList) {
        if (dtoList == null) {
            throw new NullMethodParameterException("PurchaseItemMapper", "mapToEntityList", "dtoList");
        }
        if (dtoList.isEmpty()) {
            throw new EmptyMethodParameterException("PurchaseItemMapper", "mapToEntityList", "dtoList");
        }
        return mapToEntityListInternal(dtoList);
    }

    @Named("mapToResponseDto")
    default PurchaseItemResponseDto mapToResponseDto(PurchaseItem entity) {
        if (entity == null) {
            throw new NullMethodParameterException("PurchaseItemMapper", "mapToResponseDto", "entity");
        }
        return mapToResponseDtoInternal(entity);
    }

    @Named("mapToResponseDtoList")
    default List<PurchaseItemResponseDto> mapToResponseDtoList(List<PurchaseItem> entityList) {
        if (entityList == null) {
            throw new NullMethodParameterException("PurchaseItemMapper", "mapToResponseDtoList", "entityList");
        }
        if (entityList.isEmpty()) {
            throw new EmptyMethodParameterException("PurchaseItemMapper", "mapToResponseDtoList", "entityList");
        }
        return mapToResponseDtoListInternal(entityList);
    }

    @AfterMapping
    default void calculateFields(@MappingTarget PurchaseItem purchaseItem) {
        purchaseItem.setTotalPrice(calculateTotalPrice(purchaseItem));
    }

    private BigDecimal calculateTotalPrice(PurchaseItem purchaseItem) {
        BigDecimal quantity = new BigDecimal(purchaseItem.getQuantity());
        return purchaseItem
                .getPrice()
                .subtract(purchaseItem.getDiscount())
                .multiply(quantity);

    }
}
