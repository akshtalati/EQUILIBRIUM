package com.equilibrium.tax;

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
@Table(name = "tax_transactions")
public class TaxTransactionEntity {
    @Id
    private UUID id;
    @Column(name = "portfolio_id", nullable = false)
    private UUID portfolioId;
    @Column(name = "transaction_type", nullable = false)
    private String transactionType;
    @Column(nullable = false)
    private String ticker;
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
    @Column(nullable = false)
    private BigDecimal quantity;
    @Column(nullable = false)
    private BigDecimal price;
    @Column(name = "gain_loss", nullable = false)
    private BigDecimal gainLoss;
    @Column(name = "tax_year", nullable = false)
    private Integer taxYear;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        createdAt = LocalDateTime.now();
    }
}
