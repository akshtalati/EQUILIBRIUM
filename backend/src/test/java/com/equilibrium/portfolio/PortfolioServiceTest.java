package com.equilibrium.portfolio;

import com.equilibrium.common.model.AssetClass;
import com.equilibrium.pricing.PriceService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PortfolioServiceTest {

    @Test
    void computesDriftAndFlagsRebalancing() {
        PortfolioRepository portfolioRepository = mock(PortfolioRepository.class);
        HoldingRepository holdingRepository = mock(HoldingRepository.class);
        TargetAllocationRepository targetRepository = mock(TargetAllocationRepository.class);
        PriceService priceService = mock(PriceService.class);

        UUID userId = UUID.randomUUID();
        UUID portfolioId = UUID.randomUUID();
        PortfolioEntity p = new PortfolioEntity();
        p.setUserId(userId);
        p.setName("Test");
        when(portfolioRepository.findByIdAndUserId(portfolioId, userId)).thenReturn(Optional.of(p));

        HoldingEntity h = new HoldingEntity();
        h.setPortfolioId(portfolioId);
        h.setTicker("AAPL");
        h.setAssetClass(AssetClass.STOCKS);
        h.setQuantity(BigDecimal.TEN);
        h.setPurchasePrice(BigDecimal.valueOf(100));
        h.setPurchaseDate(LocalDate.now());
        h.setCostBasis(BigDecimal.valueOf(1000));
        when(holdingRepository.findByPortfolioId(portfolioId)).thenReturn(List.of(h));
        when(priceService.getCurrentPrice("AAPL")).thenReturn(BigDecimal.valueOf(200));

        TargetAllocationEntity t = new TargetAllocationEntity();
        t.setPortfolioId(portfolioId);
        t.setAssetClass(AssetClass.STOCKS);
        t.setTargetPercentage(BigDecimal.valueOf(0.50));
        when(targetRepository.findByPortfolioId(portfolioId)).thenReturn(List.of(t));

        PortfolioService service = new PortfolioService(portfolioRepository, holdingRepository, targetRepository, priceService);
        var response = service.allocation(userId, portfolioId, BigDecimal.valueOf(0.02));

        assertTrue(response.rebalancingNeeded());
    }
}
