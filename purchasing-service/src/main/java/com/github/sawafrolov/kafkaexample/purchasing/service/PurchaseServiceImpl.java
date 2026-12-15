package com.github.sawafrolov.kafkaexample.purchasing.service;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.mapper.PurchaseMapper;
import com.github.sawafrolov.kafkaexample.purchasing.repository.PurchaseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;

    private final PurchaseMapper purchaseMapper;

    @Override
    @Transactional
    public PurchaseResponseDto createPurchase(PurchaseCreateRequestDto purchaseCreateDto) {
        Purchase purchase = purchaseMapper.mapToEntity(purchaseCreateDto);
        Purchase result = purchaseRepository.save(purchase);
        return purchaseMapper.mapToResponseDto(result);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseResponseDto> findAllPurchasesByCustomerId(UUID customerId) {
        return purchaseRepository
                .findAllPurchasesByCustomerId(customerId)
                .stream()
                .map(purchaseMapper::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseResponseDto getPurchaseById(UUID purchaseId) throws EntityNotFoundException {
        return purchaseRepository
                .findById(purchaseId)
                .map(purchaseMapper::mapToResponseDto)
                .orElseThrow(EntityNotFoundException::new);
    }
}
