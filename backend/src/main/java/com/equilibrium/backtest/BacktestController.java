package com.equilibrium.backtest;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class BacktestController {
    private final BacktestService backtestService;

    public BacktestController(BacktestService backtestService) {
        this.backtestService = backtestService;
    }

    @PostMapping("/portfolios/{portfolioId}/backtest")
    public BacktestService.SubmitResponse submit(@PathVariable UUID portfolioId, @RequestBody String payload) {
        BacktestRunEntity run = backtestService.submit(portfolioId, payload);
        return new BacktestService.SubmitResponse(run.getId(), run.getStatus());
    }

    @GetMapping("/backtests/{backtestId}")
    public BacktestService.ResultResponse get(@PathVariable UUID backtestId) {
        BacktestRunEntity run = backtestService.get(backtestId);
        return new BacktestService.ResultResponse(run.getId(), run.getStatus(), run.getResultPayload());
    }
}
