package com.github.sawafrolov.kafkaexample.purchasing.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class PurchaseItemPk implements Serializable {

    private Purchase purchase;

    private UUID productId;
}
