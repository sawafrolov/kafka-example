package com.github.sawafrolov.kafkaexample.purchasing.dto.purchase;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class PurchaseDto {

    private UUID customerId;

    @NotNull
    private UUID shopId;

    @NotNull
    private LocalDateTime dateTime;

    @Valid
    @NotEmpty
    private List<PurchaseItemDto> cart;

    @NotNull
    @PositiveOrZero
    private BigDecimal discount = BigDecimal.ZERO;
}
