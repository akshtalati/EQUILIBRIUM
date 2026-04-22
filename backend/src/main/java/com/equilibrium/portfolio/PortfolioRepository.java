package com.equilibrium.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PortfolioRepository extends JpaRepository<PortfolioEntity, UUID> {
    List<PortfolioEntity> findByUserId(UUID userId);
    Optional<PortfolioEntity> findByIdAndUserId(UUID id, UUID userId);
}
