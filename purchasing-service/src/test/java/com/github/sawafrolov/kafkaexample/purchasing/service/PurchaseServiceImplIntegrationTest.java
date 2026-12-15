package com.github.sawafrolov.kafkaexample.purchasing.service;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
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

import java.util.List;
import java.util.UUID;

import static com.github.sawafrolov.kafkaexample.purchasing.util.CreationUtil.createPurchaseWithMultipleItems;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
