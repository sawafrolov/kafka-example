package com.github.sawafrolov.kafkaexample.purchasing.dto.purchase;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseResponseDto extends PurchaseDto {

    private UUID id;

    private BigDecimal cartPrice;

    private BigDecimal cartDiscount;

    private BigDecimal totalDiscount;

    private BigDecimal totalDiscountPercent;

    private BigDecimal totalPrice;
}
