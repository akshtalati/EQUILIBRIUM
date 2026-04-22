package com.equilibrium.rebalancing;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}")
public class RebalancingController {
    private final RebalancingService rebalancingService;

    public RebalancingController(RebalancingService rebalancingService) {
        this.rebalancingService = rebalancingService;
    }

    @GetMapping("/recommendations/rebalancing")
    public RebalancingService.RecommendationResponse recommendations(Principal principal, @PathVariable UUID portfolioId,
                                                                     @RequestParam(defaultValue = "0.02") BigDecimal threshold) {
        return rebalancingService.recommend(UUID.fromString(principal.getName()), portfolioId, threshold);
    }

    @PostMapping("/rebalance")
    public RebalancingService.ExecutionResponse execute(@PathVariable UUID portfolioId,
                                                        @RequestBody RebalancingService.ExecuteRequest request) {
        return rebalancingService.execute(portfolioId, request);
    }
}
