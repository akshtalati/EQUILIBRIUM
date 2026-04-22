package com.equilibrium.analytics;

import com.equilibrium.portfolio.HoldingEntity;
import com.equilibrium.portfolio.PortfolioService;
import com.equilibrium.pricing.PriceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class AnalyticsService {
    private final PortfolioService portfolioService;
    private final PriceService priceService;

    public AnalyticsService(PortfolioService portfolioService, PriceService priceService) {
        this.portfolioService = portfolioService;
        this.priceService = priceService;
    }

    public RiskResponse risk(UUID userId, UUID portfolioId, int lookbackDays) {
        List<HoldingEntity> holdings = portfolioService.holdings(userId, portfolioId);
        BigDecimal total = BigDecimal.ZERO;
        for (HoldingEntity h : holdings) {
            total = total.add(h.getQuantity().multiply(priceService.getCurrentPrice(h.getTicker())));
        }
        BigDecimal volatility = BigDecimal.valueOf(Math.min(50, holdings.size() * 2.0 + 8));
        BigDecimal sharpe = BigDecimal.ONE.add(BigDecimal.valueOf(holdings.size()).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
        return new RiskResponse(portfolioId, lookbackDays, volatility, sharpe, BigDecimal.valueOf(-15.0), BigDecimal.valueOf(-2.0), total);
    }

    public record RiskResponse(UUID portfolioId, int lookbackPeriod, BigDecimal annualizedVolatility,
                               BigDecimal sharpeRatio, BigDecimal maxDrawdown, BigDecimal var95,
                               BigDecimal notional) {}
}
