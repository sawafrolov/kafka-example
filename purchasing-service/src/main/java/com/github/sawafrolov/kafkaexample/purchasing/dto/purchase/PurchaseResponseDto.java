package com.github.sawafrolov.kafkaexample.purchasing.dto.purchase;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemResponseDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseResponseDto extends PurchaseDto {

    private UUID id;

    private List<PurchaseItemResponseDto> cart;

    private BigDecimal cartPrice;

    private BigDecimal cartDiscount;

    private BigDecimal totalDiscount;

    private BigDecimal totalPrice;
}
