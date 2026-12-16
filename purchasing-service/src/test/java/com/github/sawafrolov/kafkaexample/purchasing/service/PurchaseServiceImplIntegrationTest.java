package com.github.sawafrolov.kafkaexample.purchasing.service;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchaseitem.PurchaseItemCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.entity.PurchaseItem;
import com.github.sawafrolov.kafkaexample.purchasing.exception.EmptyPurchaseCartException;
import com.github.sawafrolov.kafkaexample.purchasing.exception.NullMethodParameterException;
import com.github.sawafrolov.kafkaexample.purchasing.repository.PurchaseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.github.sawafrolov.kafkaexample.purchasing.util.AssertionUtil.assertEqualsForLocalDateTime;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseCreateRequestDto;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseItemCreateRequestDto;
import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseWithMultipleItems;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest
public class PurchaseServiceImplIntegrationTest {

    @Container
    @ServiceConnection
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres");

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @AfterEach
    public void tearDown() {
        purchaseRepository.deleteAll();
    }

    @Test
    public void createPurchase_shouldThrowsException_whenRequestDtoIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseService.createPurchase(null)
        );
    }

    @Test
    public void createPurchase_shouldThrowsException_whenRequestDtoCartIsEmpty() {
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(), "0.00", true);
        assertThrows(
                EmptyPurchaseCartException.class,
                () -> purchaseService.createPurchase(purchaseDto)
        );
    }

    @Test
    public void createPurchase_shouldSavePurchase_whenRequestDtoCartHasSingleItem() {
        PurchaseItemCreateRequestDto itemDto = createPurchaseItemCreateRequestDto(3, "100.00", "15.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(itemDto), "20.00", true);

        PurchaseResponseDto result = purchaseService.createPurchase(purchaseDto);
        assertNotNull(result.getId());
        UUID purchaseId = result.getId();

        Optional<Purchase> savedPurchaseOpt = purchaseRepository.findById(purchaseId);
        assertFalse(savedPurchaseOpt.isEmpty(), "Purchase not saved");

        Purchase savedPurchase = savedPurchaseOpt.get();
        assertEquals(purchaseDto.getCustomerId(), savedPurchase.getCustomerId());
        assertEquals(purchaseDto.getShopId(), savedPurchase.getShopId());
        assertEqualsForLocalDateTime(purchaseDto.getDateTime(), savedPurchase.getDateTime());
        assertEquals(purchaseDto.getDiscount(), savedPurchase.getDiscount());
        assertEquals(1, result.getCart().size());

        PurchaseItem item = savedPurchase.getCart().getFirst();
        assertEquals(itemDto.getProductId(), item.getProductId());
        assertEquals(itemDto.getQuantity(), item.getQuantity());
        assertEquals(itemDto.getPrice(), item.getPrice());
        assertEquals(itemDto.getDiscount(), item.getDiscount());
        assertEquals(new BigDecimal("255.00"), item.getTotalPrice());

        assertEquals(new BigDecimal("300.00"), savedPurchase.getCartPrice());
        assertEquals(new BigDecimal("45.00"), savedPurchase.getCartDiscount());
        assertEquals(new BigDecimal("65.00"), savedPurchase.getTotalDiscount());
        assertEquals(new BigDecimal("235.00"), savedPurchase.getTotalPrice());
    }

    @Test
    public void createPurchase_shouldSavePurchase_whenRequestDtoCartHasMultipleItems() {
        PurchaseItemCreateRequestDto firstItemDto = createPurchaseItemCreateRequestDto(2, "100.00", "10.00");
        PurchaseItemCreateRequestDto secondItemDto = createPurchaseItemCreateRequestDto(3, "50.00", "5.00");
        PurchaseCreateRequestDto purchaseDto = createPurchaseCreateRequestDto(List.of(firstItemDto, secondItemDto), "10.00", true);

        PurchaseResponseDto result = purchaseService.createPurchase(purchaseDto);
        assertNotNull(result.getId());
        UUID purchaseId = result.getId();

        Optional<Purchase> savedPurchaseOpt = purchaseRepository.findById(purchaseId);
        assertFalse(savedPurchaseOpt.isEmpty(), "Purchase not saved");

        Purchase savedPurchase = savedPurchaseOpt.get();
        assertEquals(purchaseDto.getCustomerId(), savedPurchase.getCustomerId());
        assertEquals(purchaseDto.getShopId(), savedPurchase.getShopId());
        assertEqualsForLocalDateTime(purchaseDto.getDateTime(), savedPurchase.getDateTime());
        assertEquals(purchaseDto.getDiscount(), savedPurchase.getDiscount());
        assertEquals(2, savedPurchase.getCart().size());

        PurchaseItem firstItem = savedPurchase.getCart().getFirst();
        assertEquals(firstItemDto.getProductId(), firstItem.getProductId());
        assertEquals(firstItemDto.getQuantity(), firstItem.getQuantity());
        assertEquals(firstItemDto.getPrice(), firstItem.getPrice());
        assertEquals(firstItemDto.getDiscount(), firstItem.getDiscount());
        assertEquals(new BigDecimal("180.00"), firstItem.getTotalPrice());

        PurchaseItem secondItem = savedPurchase.getCart().getLast();
        assertEquals(secondItemDto.getProductId(), secondItem.getProductId());
        assertEquals(secondItemDto.getQuantity(), secondItem.getQuantity());
        assertEquals(secondItemDto.getPrice(), secondItem.getPrice());
        assertEquals(secondItemDto.getDiscount(), secondItem.getDiscount());
        assertEquals(new BigDecimal("135.00"), secondItem.getTotalPrice());

        assertEquals(new BigDecimal("350.00"), savedPurchase.getCartPrice());
        assertEquals(new BigDecimal("35.00"), savedPurchase.getCartDiscount());
        assertEquals(new BigDecimal("45.00"), savedPurchase.getTotalDiscount());
        assertEquals(new BigDecimal("305.00"), savedPurchase.getTotalPrice());
    }

    @Test
    public void findAllByCustomerId_shouldThrowsException_whenCustomerIdIsNull() {
        assertThrows(
                NullMethodParameterException.class,
                () -> purchaseService.findAllPurchasesByCustomerId(null)
        );
    }

    @Test
    public void findAllByCustomerId_shouldReturnEmptyList_whenPurchasesTableIsEmpty() {
        assertTrue(purchaseService.findAllPurchasesByCustomerId(UUID.randomUUID()).isEmpty());
    }

    @Test
    public void findAllByCustomerId_shouldReturnEmptyList_whenPurchasesTableNotContainsMatches() {
        Purchase purchase1 = createPurchaseWithMultipleItems();
        Purchase purchase2 = createPurchaseWithMultipleItems();
        Purchase purchase3 = createPurchaseWithMultipleItems();
        purchase3.setCustomerId(null);
        assertNotEquals(purchase1.getCustomerId(), purchase2.getCustomerId());

        UUID customerId = UUID.randomUUID();
        assertNotEquals(purchase1.getCustomerId(), customerId);
        assertNotEquals(purchase2.getCustomerId(), customerId);

        List<Purchase> purchaseList = List.of(purchase1, purchase2, purchase3);
        purchaseRepository.saveAll(purchaseList);
        assertTrue(purchaseService.findAllPurchasesByCustomerId(customerId).isEmpty());
    }

    @Test
    public void findAllByCustomerId_shouldReturnCorrectPurchaseList_whenPurchasesTableContainsMatches() {
        Purchase purchase1 = createPurchaseWithMultipleItems();
        Purchase purchase2 = createPurchaseWithMultipleItems();
        Purchase purchase3 = createPurchaseWithMultipleItems();
        purchase3.setCustomerId(null);
        assertNotEquals(purchase1.getCustomerId(), purchase2.getCustomerId());

        UUID customerId = UUID.randomUUID();
        assertNotEquals(purchase1.getCustomerId(), customerId);
        assertNotEquals(purchase2.getCustomerId(), customerId);

        Purchase purchase4 = createPurchaseWithMultipleItems();
        Purchase purchase5 = createPurchaseWithMultipleItems();
        purchase4.setCustomerId(customerId);
        purchase5.setCustomerId(customerId);

        List<Purchase> purchaseList = List.of(purchase1, purchase2, purchase3, purchase4, purchase5);
        purchaseRepository.saveAll(purchaseList);

        List<PurchaseResponseDto> result = purchaseService.findAllPurchasesByCustomerId(customerId);
        assertEquals(2, result.size());
        assertEquals(customerId, result.getFirst().getCustomerId());
        assertEquals(customerId, result.getLast().getCustomerId());
    }

    @Test
    public void getPurchaseById_shouldThrowsException_whenIdIsNull() {
        assertThrows(
                InvalidDataAccessApiUsageException.class,
                () -> purchaseService.getPurchaseById(null)
        );
    }

    @Test
    public void getPurchaseById_shouldThrowsException_whenPurchasesTableIsEmpty() {
        assertThrows(
                EntityNotFoundException.class,
                () -> purchaseService.getPurchaseById(UUID.randomUUID())
        );
    }

    @Test
    public void getPurchaseById_shouldThrowsException_whenPurchasesTableNotContainsMatches() {
        Purchase purchase1 = createPurchaseWithMultipleItems();
        Purchase savedPurchase1 = purchaseRepository.save(purchase1);
        UUID purchaseId1 = savedPurchase1.getId();

        Purchase purchase2 = createPurchaseWithMultipleItems();
        Purchase savedPurchase2 = purchaseRepository.save(purchase2);
        UUID purchaseId2 = savedPurchase2.getId();

        UUID purchaseId = UUID.randomUUID();
        assertNotEquals(purchaseId1, purchaseId);
        assertNotEquals(purchaseId2, purchaseId);

        assertThrows(
                EntityNotFoundException.class,
                () -> purchaseService.getPurchaseById(purchaseId)
        );
    }

    @Test
    public void getPurchaseById_shouldReturnCorrectPurchase_whenPurchasesTableContainsMatch() {
        Purchase purchase1 = createPurchaseWithMultipleItems();
        Purchase purchase2 = createPurchaseWithMultipleItems();
        purchaseRepository.saveAll(List.of(purchase1, purchase2));

        Purchase purchase3 = createPurchaseWithMultipleItems();
        Purchase savedPurchase3 = purchaseRepository.save(purchase3);
        UUID purchaseId = savedPurchase3.getId();

        PurchaseResponseDto result = purchaseService.getPurchaseById(purchaseId);
        assertEquals(purchaseId, result.getId());
    }
}
