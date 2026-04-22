package com.equilibrium.portfolio;

import com.equilibrium.common.model.AssetClass;
import com.equilibrium.pricing.PriceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    private final HoldingRepository holdingRepository;
    private final TargetAllocationRepository targetAllocationRepository;
    private final PriceService priceService;

    public PortfolioService(PortfolioRepository portfolioRepository, HoldingRepository holdingRepository,
                            TargetAllocationRepository targetAllocationRepository, PriceService priceService) {
        this.portfolioRepository = portfolioRepository;
        this.holdingRepository = holdingRepository;
        this.targetAllocationRepository = targetAllocationRepository;
        this.priceService = priceService;
    }

    public PortfolioEntity create(UUID userId, CreatePortfolioRequest req) {
        PortfolioEntity p = new PortfolioEntity();
        p.setUserId(userId);
        p.setName(req.name());
        p.setDescription(req.description());
        PortfolioEntity saved = portfolioRepository.save(p);
        for (var e : req.targetAllocation().entrySet()) {
            TargetAllocationEntity t = new TargetAllocationEntity();
            t.setPortfolioId(saved.getId());
            t.setAssetClass(e.getKey());
            t.setTargetPercentage(e.getValue());
            targetAllocationRepository.save(t);
        }
        return saved;
    }

    public List<PortfolioEntity> list(UUID userId) { return portfolioRepository.findByUserId(userId); }
    public PortfolioEntity get(UUID userId, UUID portfolioId) {
        return portfolioRepository.findByIdAndUserId(portfolioId, userId).orElseThrow();
    }
    public void delete(UUID userId, UUID portfolioId) {
        PortfolioEntity p = get(userId, portfolioId);
        portfolioRepository.delete(p);
    }

    public HoldingEntity addHolding(UUID userId, UUID portfolioId, CreateHoldingRequest req) {
        get(userId, portfolioId);
        HoldingEntity h = new HoldingEntity();
        h.setPortfolioId(portfolioId);
        h.setTicker(req.ticker().toUpperCase());
        h.setAssetClass(req.assetClass());
        h.setQuantity(req.quantity());
        h.setPurchasePrice(req.purchasePrice());
        h.setPurchaseDate(req.purchaseDate());
        h.setCostBasis(req.quantity().multiply(req.purchasePrice()));
        return holdingRepository.save(h);
    }

    public List<HoldingEntity> holdings(UUID userId, UUID portfolioId) {
        get(userId, portfolioId);
        return holdingRepository.findByPortfolioId(portfolioId);
    }

    public void deleteHolding(UUID userId, UUID portfolioId, UUID holdingId) {
        get(userId, portfolioId);
        HoldingEntity h = holdingRepository.findByIdAndPortfolioId(holdingId, portfolioId).orElseThrow();
        holdingRepository.delete(h);
    }

    public AllocationResponse allocation(UUID userId, UUID portfolioId, BigDecimal threshold) {
        get(userId, portfolioId);
        List<HoldingEntity> holdings = holdingRepository.findByPortfolioId(portfolioId);
        List<TargetAllocationEntity> targets = targetAllocationRepository.findByPortfolioId(portfolioId);
        Map<AssetClass, BigDecimal> currentValue = new EnumMap<>(AssetClass.class);
        BigDecimal total = BigDecimal.ZERO;
        for (HoldingEntity h : holdings) {
            BigDecimal price = priceService.getCurrentPrice(h.getTicker());
            BigDecimal value = h.getQuantity().multiply(price);
            currentValue.merge(h.getAssetClass(), value, BigDecimal::add);
            total = total.add(value);
        }
        Map<AssetClass, BigDecimal> drift = new EnumMap<>(AssetClass.class);
        boolean needed = false;
        for (TargetAllocationEntity t : targets) {
            BigDecimal currentPct = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                    currentValue.getOrDefault(t.getAssetClass(), BigDecimal.ZERO)
                            .divide(total, 6, RoundingMode.HALF_UP);
            BigDecimal d = currentPct.subtract(t.getTargetPercentage());
            drift.put(t.getAssetClass(), d);
            if (d.abs().compareTo(threshold) > 0) needed = true;
        }
        return new AllocationResponse(total, currentValue, drift, needed);
    }

    public record CreatePortfolioRequest(String name, String description, Map<AssetClass, BigDecimal> targetAllocation) {}
    public record CreateHoldingRequest(String ticker, AssetClass assetClass, BigDecimal quantity, BigDecimal purchasePrice, java.time.LocalDate purchaseDate) {}
    public record AllocationResponse(BigDecimal totalValue, Map<AssetClass, BigDecimal> currentValue, Map<AssetClass, BigDecimal> drift, boolean rebalancingNeeded) {}
}
