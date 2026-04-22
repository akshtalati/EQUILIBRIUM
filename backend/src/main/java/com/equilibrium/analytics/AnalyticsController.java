package com.equilibrium.analytics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/risk")
    public AnalyticsService.RiskResponse risk(Principal principal, @PathVariable UUID portfolioId,
                                              @RequestParam(defaultValue = "252") int lookbackDays) {
        return analyticsService.risk(UUID.fromString(principal.getName()), portfolioId, lookbackDays);
    }
}
