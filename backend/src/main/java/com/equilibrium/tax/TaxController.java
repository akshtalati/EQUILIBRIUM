package com.equilibrium.tax;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}")
public class TaxController {
    private final TaxHarvestingService service;

    public TaxController(TaxHarvestingService service) {
        this.service = service;
    }

    @GetMapping("/tax-harvesting/opportunities")
    public TaxHarvestingService.OpportunitiesResponse opportunities(Principal principal,
                                                                    @PathVariable UUID portfolioId,
                                                                    @RequestParam Integer taxYear) {
        return service.opportunities(UUID.fromString(principal.getName()), portfolioId, taxYear);
    }
}
