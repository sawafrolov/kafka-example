package com.github.sawafrolov.kafkaexample.purchasing.repository;

import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@NotNull
@Repository
public interface PurchaseRepository extends CrudRepository<Purchase, UUID> {

    List<Purchase> findAllByCustomerId(@NotNull UUID customerId);
}
