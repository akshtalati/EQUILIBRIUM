package com.equilibrium.tax;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface TaxLotRepository extends JpaRepository<TaxLotEntity, UUID> {
    List<TaxLotEntity> findByHoldingIdOrderByPurchaseDateAsc(UUID holdingId);
}

interface TaxTransactionRepository extends JpaRepository<TaxTransactionEntity, UUID> {
}
