package com.equilibrium.pricing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Set;

@Service
public class PriceService {
    private final StringRedisTemplate redisTemplate;
    private final PriceHistoryRepository priceHistoryRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final String apiKey;

    public PriceService(StringRedisTemplate redisTemplate, PriceHistoryRepository priceHistoryRepository,
                        @Value("${app.pricing.alpha-vantage-api-key}") String apiKey) {
        this.redisTemplate = redisTemplate;
        this.priceHistoryRepository = priceHistoryRepository;
        this.apiKey = apiKey;
    }

    public BigDecimal getCurrentPrice(String ticker) {
        String key = "price:" + ticker.toUpperCase();
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) return new BigDecimal(cached);
        BigDecimal fetched = fetchFromProvider(ticker);
        redisTemplate.opsForValue().set(key, fetched.toPlainString(), Duration.ofMinutes(5));
        return fetched;
    }

    @Scheduled(cron = "${app.pricing.refresh-cron}")
    public void refreshKnownTickers() {
        Set<String> keys = redisTemplate.keys("price:*");
        if (keys == null) return;
        for (String key : keys) {
            String ticker = key.replace("price:", "");
            BigDecimal fetched = fetchFromProvider(ticker);
            redisTemplate.opsForValue().set(key, fetched.toPlainString(), Duration.ofMinutes(5));
        }
    }

    private BigDecimal fetchFromProvider(String ticker) {
        try {
            String url = "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=" + ticker + "&apikey=" + apiKey;
            String body = restTemplate.getForObject(url, String.class);
            if (body != null && body.contains("05. price")) {
                String marker = "\"05. price\": \"";
                int start = body.indexOf(marker);
                if (start > 0) {
                    int s = start + marker.length();
                    int e = body.indexOf("\"", s);
                    return new BigDecimal(body.substring(s, e));
                }
            }
        } catch (Exception ignored) {
        }
        return priceHistoryRepository.findTopByTickerOrderByPriceDateDesc(ticker.toUpperCase())
                .map(PriceHistoryEntity::getClosePrice)
                .orElse(BigDecimal.ONE);
    }
}
