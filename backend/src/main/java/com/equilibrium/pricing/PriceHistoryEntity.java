package com.equilibrium.pricing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "price_history")
public class PriceHistoryEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String ticker;
    @Column(name = "price_date", nullable = false)
    private LocalDate priceDate;
    @Column(name = "close_price", nullable = false)
    private BigDecimal closePrice;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        createdAt = LocalDateTime.now();
    }

    public BigDecimal getClosePrice() {
        return closePrice;
    }
}
