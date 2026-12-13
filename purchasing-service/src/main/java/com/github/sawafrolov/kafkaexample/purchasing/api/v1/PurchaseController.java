package com.github.sawafrolov.kafkaexample.purchasing.api.v1;

import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseCreateRequestDto;
import com.github.sawafrolov.kafkaexample.purchasing.dto.purchase.PurchaseResponseDto;
import com.github.sawafrolov.kafkaexample.purchasing.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseResponseDto createPurchase(@Valid @RequestBody PurchaseCreateRequestDto orderCreateDto) {
        return purchaseService.createPurchase(orderCreateDto);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PurchaseResponseDto> findAllPurchasesByCustomerId(@RequestParam UUID customerId) {
        return purchaseService.findAllPurchasesByCustomerId(customerId);
    }

    @GetMapping("/{purchaseId}")
    @ResponseStatus(HttpStatus.OK)
    public PurchaseResponseDto getPurchase(@PathVariable UUID purchaseId) {
        return purchaseService.getPurchaseById(purchaseId);
    }
}
