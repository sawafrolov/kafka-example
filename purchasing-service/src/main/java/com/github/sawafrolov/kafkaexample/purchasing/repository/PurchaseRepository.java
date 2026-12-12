package com.github.sawafrolov.kafkaexample.purchasing.repository;

import com.github.sawafrolov.kafkaexample.purchasing.entity.Purchase;
import com.github.sawafrolov.kafkaexample.purchasing.exceptions.NullMethodParameterException;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PurchaseRepository extends CrudRepository<Purchase, UUID> {

    List<Purchase> findAllByCustomerId(UUID customerId);

    default List<Purchase> findAllPurchasesByCustomerId(UUID customerId) {
        if (customerId == null) {
            throw new NullMethodParameterException("PurchaseRepository", "findAllPurchasesByCustomerId", "customerId");
        }
        return findAllByCustomerId(customerId);
    }
}
