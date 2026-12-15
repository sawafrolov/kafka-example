package com.github.sawafrolov.kafkaexample.purchasing.dto.purchase;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.validation.constraint.DiscountLessThanOrEqualCartPrice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Getter
@Setter
@Validated
@SuperBuilder
@NoArgsConstructor
@DiscountLessThanOrEqualCartPrice
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseCreateRequestDto extends PurchaseDto {

    @Valid
    @NotEmpty
    private List<PurchaseItemCreateRequestDto> cart;
}
