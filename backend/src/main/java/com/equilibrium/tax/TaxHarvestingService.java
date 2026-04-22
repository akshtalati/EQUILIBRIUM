package com.equilibrium.tax;

import com.equilibrium.portfolio.HoldingEntity;
import com.equilibrium.portfolio.PortfolioService;
import com.equilibrium.pricing.PriceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TaxHarvestingService {
    private final PortfolioService portfolioService;
    private final PriceService priceService;

    public TaxHarvestingService(PortfolioService portfolioService, PriceService priceService) {
        this.portfolioService = portfolioService;
        this.priceService = priceService;
    }

    public OpportunitiesResponse opportunities(UUID userId, UUID portfolioId, Integer taxYear) {
        List<HoldingEntity> holdings = portfolioService.holdings(userId, portfolioId);
        List<Opportunity> opportunities = new ArrayList<>();
        BigDecimal totalBenefit = BigDecimal.ZERO;
        for (HoldingEntity h : holdings) {
            BigDecimal current = priceService.getCurrentPrice(h.getTicker());
            BigDecimal pnl = current.subtract(h.getPurchasePrice()).multiply(h.getQuantity());
            if (pnl.signum() >= 0) continue;
            BigDecimal loss = pnl.abs();
            long days = java.time.temporal.ChronoUnit.DAYS.between(h.getPurchaseDate(), LocalDate.now());
            String risk = days < 30 ? "HIGH" : days < 60 ? "MEDIUM" : "LOW";
            BigDecimal benefit = loss.multiply(BigDecimal.valueOf(0.30)).setScale(2, RoundingMode.HALF_UP);
            totalBenefit = totalBenefit.add(benefit);
            opportunities.add(new Opportunity(h.getId(), h.getTicker(), loss, benefit, risk, "HARVEST_NOW"));
        }
        return new OpportunitiesResponse(portfolioId, taxYear, opportunities, totalBenefit);
    }

    public record Opportunity(UUID holdingId, String ticker, BigDecimal unrealizedLoss, BigDecimal taxBenefit,
                              String washSaleRisk, String recommendation) {}
    public record OpportunitiesResponse(UUID portfolioId, Integer taxYear, List<Opportunity> harvestableOpportunities,
                                        BigDecimal totalTaxBenefit) {}
}
