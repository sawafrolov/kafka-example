package com.github.sawafrolov.kafkaexample.purchasing.service;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.mapper.PurchaseMapper;
import com.github.sawafrolov.kafkaexample.purchasing.repository.PurchaseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseCreateRequestDtoWithMultipleItems;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseResponseDtoWithMultipleItems;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseWithMultipleItems;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PurchaseServiceImplTest {

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private PurchaseMapper purchaseMapper;

    @InjectMocks
    private PurchaseServiceImpl purchaseService;

    @Test
    public void createPurchase_shouldSavePurchaseAndReturnPurchaseResponseDto() {
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDtoWithMultipleItems();
        Purchase purchase = createPurchaseWithMultipleItems();
        when(purchaseMapper.mapToEntity(purchaseDto))
                .thenReturn(purchase);

        UUID purchaseId = UUID.randomUUID();
        Purchase savedPurchase = createPurchaseWithMultipleItems();
        savedPurchase.setId(purchaseId);
        when(purchaseRepository.save(purchase))
                .thenReturn(savedPurchase);

        PurchaseResponseDto purchaseResponseDto = createPurchaseResponseDtoWithMultipleItems();
        purchaseResponseDto.setId(purchaseId);
        when(purchaseMapper.mapToResponseDto(savedPurchase))
                .thenReturn(purchaseResponseDto);

        purchaseService.createPurchase(purchaseDto);
        verify(purchaseMapper).mapToEntity(purchaseDto);
        verify(purchaseRepository).save(purchase);
        verify(purchaseMapper).mapToResponseDto(savedPurchase);
    }

    @Test
    public void findAllByCustomerId_shouldReturnEmptyList_whenPurchasesNotFound() {
        UUID customerId = UUID.randomUUID();
        when(purchaseRepository.findAllPurchasesByCustomerId(customerId))
                .thenReturn(List.of());

        List<PurchaseResponseDto> result = purchaseService.findAllPurchasesByCustomerId(customerId);
        assertTrue(result.isEmpty());
        verify(purchaseMapper, never()).mapToResponseDto(any());
    }

    @Test
    public void findAllByCustomerId_shouldReturnPurchases_whenPurchasesFound() {
        UUID customerId = UUID.randomUUID();
        Purchase purchase1 = createPurchaseWithMultipleItems();
        Purchase purchase2 = createPurchaseWithMultipleItems();
        purchase1.setCustomerId(customerId);
        purchase2.setCustomerId(customerId);

        List<Purchase> purchases = List.of(purchase1, purchase2);
        when(purchaseRepository.findAllPurchasesByCustomerId(customerId))
                .thenReturn(purchases);

        PurchaseResponseDto purchaseResponseDto1 = createPurchaseResponseDtoWithMultipleItems();
        PurchaseResponseDto purchaseResponseDto2 = createPurchaseResponseDtoWithMultipleItems();
        purchaseResponseDto1.setCustomerId(customerId);
        purchaseResponseDto2.setCustomerId(customerId);
        when(purchaseMapper.mapToResponseDto(purchase1))
                .thenReturn(purchaseResponseDto1);
        when(purchaseMapper.mapToResponseDto(purchase2))
                .thenReturn(purchaseResponseDto2);

        purchaseService.findAllPurchasesByCustomerId(customerId);
        verify(purchaseRepository).findAllPurchasesByCustomerId(customerId);
        verify(purchaseMapper).mapToResponseDto(purchase1);
        verify(purchaseMapper).mapToResponseDto(purchase2);
    }

    @Test
    public void getPurchaseById_shouldThrowsException_whenPurchaseNotFound() {
        UUID purchaseId = UUID.randomUUID();
        when(purchaseRepository.findById(purchaseId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> purchaseService.getPurchaseById(purchaseId)
        );

        verify(purchaseMapper, never()).mapToResponseDto(any());
    }

    @Test
    public void getPurchaseById_shouldReturnPurchase_whenPurchaseFound() {
        Purchase purchase = createPurchaseWithMultipleItems();
        when(purchaseRepository.findById(purchase.getId()))
                .thenReturn(Optional.of(purchase));

        PurchaseResponseDto purchaseResponseDto = createPurchaseResponseDtoWithMultipleItems();
        purchaseResponseDto.setId(purchase.getId());
        when(purchaseMapper.mapToResponseDto(purchase))
                .thenReturn(purchaseResponseDto);

        purchaseService.getPurchaseById(purchase.getId());
        verify(purchaseRepository).findById(purchase.getId());
        verify(purchaseMapper).mapToResponseDto(purchase);
    }
}
