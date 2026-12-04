package com.github.sawafrolov.kafkaexample.purchasing.mapper;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PurchaseItemMapper {

    @Mapping(target = "totalPrice", ignore = true)
    PurchaseItem mapToEntity(PurchaseItemCreateRequestDto dto);

    List<PurchaseItem> mapToEntity(List<PurchaseItemCreateRequestDto> dtoList);

    PurchaseItemResponseDto mapToResponseDto(PurchaseItem entity);

    List<PurchaseItemDto> mapToResponseDtoList(List<PurchaseItem> entityList);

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
