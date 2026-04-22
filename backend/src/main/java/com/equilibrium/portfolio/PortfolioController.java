package com.equilibrium.portfolio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios")
public class PortfolioController {
    private final PortfolioService portfolioService;
    private final BigDecimal defaultThreshold;

    public PortfolioController(PortfolioService portfolioService,
                               @Value("${app.rebalancing.drift-threshold}") BigDecimal defaultThreshold) {
        this.portfolioService = portfolioService;
        this.defaultThreshold = defaultThreshold;
    }

    @PostMapping
    public PortfolioEntity create(Principal principal, @RequestBody PortfolioService.CreatePortfolioRequest req) {
        return portfolioService.create(UUID.fromString(principal.getName()), req);
    }

    @GetMapping
    public List<PortfolioEntity> list(Principal principal) {
        return portfolioService.list(UUID.fromString(principal.getName()));
    }

    @GetMapping("/{portfolioId}")
    public PortfolioEntity get(Principal principal, @PathVariable UUID portfolioId) {
        return portfolioService.get(UUID.fromString(principal.getName()), portfolioId);
    }

    @DeleteMapping("/{portfolioId}")
    public void delete(Principal principal, @PathVariable UUID portfolioId) {
        portfolioService.delete(UUID.fromString(principal.getName()), portfolioId);
    }

    @PostMapping("/{portfolioId}/holdings")
    public HoldingEntity addHolding(Principal principal, @PathVariable UUID portfolioId,
                                    @RequestBody PortfolioService.CreateHoldingRequest req) {
        return portfolioService.addHolding(UUID.fromString(principal.getName()), portfolioId, req);
    }

    @GetMapping("/{portfolioId}/holdings")
    public List<HoldingEntity> holdings(Principal principal, @PathVariable UUID portfolioId) {
        return portfolioService.holdings(UUID.fromString(principal.getName()), portfolioId);
    }

    @DeleteMapping("/{portfolioId}/holdings/{holdingId}")
    public void deleteHolding(Principal principal, @PathVariable UUID portfolioId, @PathVariable UUID holdingId) {
        portfolioService.deleteHolding(UUID.fromString(principal.getName()), portfolioId, holdingId);
    }

    @GetMapping("/{portfolioId}/allocation")
    public PortfolioService.AllocationResponse allocation(Principal principal, @PathVariable UUID portfolioId,
                                                          @RequestParam(required = false) BigDecimal threshold) {
        return portfolioService.allocation(UUID.fromString(principal.getName()), portfolioId,
                threshold == null ? defaultThreshold : threshold);
    }
}
