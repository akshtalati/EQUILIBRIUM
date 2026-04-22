package com.equilibrium.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TargetAllocationRepository extends JpaRepository<TargetAllocationEntity, UUID> {
    List<TargetAllocationEntity> findByPortfolioId(UUID portfolioId);
}
