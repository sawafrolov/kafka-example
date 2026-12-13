package com.github.sawafrolov.kafkaexample.purchasing.service;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.UUID;

public interface PurchaseService {

    PurchaseResponseDto createPurchase(PurchaseCreateRequestDto orderCreateDto);

    List<PurchaseResponseDto> findAllPurchasesByCustomerId(UUID customerId);

    PurchaseResponseDto getPurchaseById(UUID purchaseId) throws EntityNotFoundException;
}
