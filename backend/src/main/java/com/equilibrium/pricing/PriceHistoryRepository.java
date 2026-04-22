package com.equilibrium.pricing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntity, UUID> {
    Optional<PriceHistoryEntity> findTopByTickerOrderByPriceDateDesc(String ticker);
}
