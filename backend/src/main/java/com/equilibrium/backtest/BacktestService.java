package com.equilibrium.backtest;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class BacktestService {
    private final BacktestRunRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public BacktestService(BacktestRunRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public BacktestRunEntity submit(UUID portfolioId, String payload) {
        BacktestRunEntity run = new BacktestRunEntity();
        run.setPortfolioId(portfolioId);
        run.setStatus("PROCESSING");
        run.setRequestPayload(payload);
        BacktestRunEntity saved = repository.save(run);
        rabbitTemplate.convertAndSend("backtest.queue", saved.getId().toString());
        return saved;
    }

    public BacktestRunEntity get(UUID id) { return repository.findById(id).orElseThrow(); }

    @RabbitListener(queues = "backtest.queue")
    public void process(String runId) {
        BacktestRunEntity run = repository.findById(UUID.fromString(runId)).orElseThrow();
        run.setStatus("COMPLETED");
        run.setResultPayload("{\"return\": 0.18, \"volatility\": 0.12}");
        repository.save(run);
    }

    @Configuration
    static class QueueConfig {
        @Bean
        org.springframework.amqp.core.Queue backtestQueue() {
            return new org.springframework.amqp.core.Queue("backtest.queue", true);
        }
    }

    public record SubmitResponse(UUID backtestId, String status) {}
    public record ResultResponse(UUID backtestId, String status, String results) {}
}
