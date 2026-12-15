package com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.sawafrolov.kafkaexample.purchasing.validation.constraint.DiscountLessThanOrEqualPrice;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@SuperBuilder
@NoArgsConstructor
@DiscountLessThanOrEqualPrice
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseItemCreateRequestDto extends PurchaseItemDto {
}
