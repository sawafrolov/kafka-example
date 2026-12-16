package com.github.sawafrolov.kafkaexample.purchasing.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "purchases")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Purchase {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(name = "date_time", nullable = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateTime;

    @OneToMany(mappedBy = "purchase", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<PurchaseItem> cart;

    @Column(name = "cart_price", nullable = false)
    private BigDecimal cartPrice;

    @Column(name = "cart_discount", nullable = false)
    private BigDecimal cartDiscount;

    @Column(name = "discount", nullable = false)
    private BigDecimal discount;

    @Column(name = "total_discount", nullable = false)
    private BigDecimal totalDiscount;

    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;

    @Builder
    public Purchase(
            UUID customerId,
            UUID shopId,
            LocalDateTime dateTime,
            List<PurchaseItem> cart,
            BigDecimal cartPrice,
            BigDecimal cartDiscount,
            BigDecimal discount,
            BigDecimal totalDiscount,
            BigDecimal totalPrice
    ) {
        this.customerId = customerId;
        this.shopId = shopId;
        this.dateTime = dateTime;
        this.cartPrice = cartPrice;
        this.cartDiscount = cartDiscount;
        this.discount = discount;
        this.totalDiscount = totalDiscount;
        this.totalPrice = totalPrice;

        this.cart = new ArrayList<>();
        cart.forEach(item -> {
            item.setPurchase(this);
            this.cart.add(item);
        });
    }
}
