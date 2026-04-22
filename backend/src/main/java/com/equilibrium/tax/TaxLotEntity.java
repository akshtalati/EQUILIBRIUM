package com.equilibrium.tax;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tax_lots")
public class TaxLotEntity {
    @Id
    private UUID id;
    @Column(name = "holding_id", nullable = false)
    private UUID holdingId;
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;
    @Column(name = "purchase_price", nullable = false)
    private BigDecimal purchasePrice;
    @Column(nullable = false)
    private BigDecimal quantity;
    @Column(name = "cost_basis", nullable = false)
    private BigDecimal costBasis;
    @Column(name = "fifo_order", nullable = false)
    private Integer fifoOrder;
    @Column(name = "is_harvested")
    private Boolean isHarvested = false;
    @Column(name = "harvested_date")
    private LocalDate harvestedDate;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        createdAt = LocalDateTime.now();
    }

    public UUID getHoldingId() { return holdingId; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public BigDecimal getQuantity() { return quantity; }
}
