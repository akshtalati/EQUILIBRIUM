package com.equilibrium.rebalancing;

import com.equilibrium.common.model.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    private UUID id;
    @Column(name = "portfolio_id", nullable = false)
    private UUID portfolioId;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;
    @Column(nullable = false)
    private String ticker;
    @Column(nullable = false)
    private BigDecimal quantity;
    @Column(nullable = false)
    private BigDecimal price;
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
    private String notes;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        createdAt = LocalDateTime.now();
    }

    public void setPortfolioId(UUID portfolioId) { this.portfolioId = portfolioId; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public UUID getId() { return id; }
}
