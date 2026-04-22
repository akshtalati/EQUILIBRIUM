package com.equilibrium.rebalancing;

import com.equilibrium.common.model.AssetClass;
import com.equilibrium.common.model.TransactionType;
import com.equilibrium.portfolio.HoldingEntity;
import com.equilibrium.portfolio.PortfolioService;
import com.equilibrium.pricing.PriceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class RebalancingService {
    private final PortfolioService portfolioService;
    private final PriceService priceService;
    private final TransactionRepository transactionRepository;

    public RebalancingService(PortfolioService portfolioService, PriceService priceService, TransactionRepository transactionRepository) {
        this.portfolioService = portfolioService;
        this.priceService = priceService;
        this.transactionRepository = transactionRepository;
    }

    public RecommendationResponse recommend(UUID userId, UUID portfolioId, BigDecimal threshold) {
        PortfolioService.AllocationResponse allocation = portfolioService.allocation(userId, portfolioId, threshold);
        List<HoldingEntity> holdings = portfolioService.holdings(userId, portfolioId);
        BigDecimal total = allocation.totalValue();
        List<Trade> trades = new ArrayList<>();
        for (var d : allocation.drift().entrySet()) {
            if (d.getValue().abs().compareTo(threshold) <= 0) continue;
            BigDecimal amount = d.getValue().abs().multiply(total).setScale(2, RoundingMode.HALF_UP);
            Optional<HoldingEntity> candidate = holdings.stream().filter(h -> h.getAssetClass() == d.getKey()).findFirst();
            if (candidate.isEmpty()) continue;
            HoldingEntity h = candidate.get();
            BigDecimal price = priceService.getCurrentPrice(h.getTicker());
            BigDecimal qty = amount.divide(price, 8, RoundingMode.HALF_UP);
            String action = d.getValue().signum() > 0 ? "SELL" : "BUY";
            if (amount.compareTo(BigDecimal.valueOf(100)) >= 0) {
                trades.add(new Trade(action, h.getTicker(), d.getKey(), qty, price, amount, "Drift correction"));
            }
        }
        return new RecommendationResponse(portfolioId, trades);
    }

    public ExecutionResponse execute(UUID portfolioId, ExecuteRequest request) {
        List<UUID> ids = new ArrayList<>();
        for (TradeRequest t : request.trades()) {
            TransactionEntity tx = new TransactionEntity();
            tx.setPortfolioId(portfolioId);
            tx.setTicker(t.ticker());
            tx.setQuantity(t.quantity());
            tx.setPrice(priceService.getCurrentPrice(t.ticker()));
            tx.setTransactionDate(LocalDate.now());
            tx.setTransactionType("BUY".equalsIgnoreCase(t.action()) ? TransactionType.BUY : TransactionType.SELL);
            ids.add(transactionRepository.save(tx).getId());
        }
        return new ExecutionResponse(ids, "EXECUTED");
    }

    public record Trade(String action, String ticker, AssetClass assetClass, BigDecimal quantity,
                        BigDecimal estimatedPrice, BigDecimal estimatedAmount, String rationale) {}
    public record RecommendationResponse(UUID portfolioId, List<Trade> recommendations) {}
    public record TradeRequest(String action, String ticker, BigDecimal quantity) {}
    public record ExecuteRequest(List<TradeRequest> trades) {}
    public record ExecutionResponse(List<UUID> transactionIds, String status) {}
}
