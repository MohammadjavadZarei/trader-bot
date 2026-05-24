package com.bot.trader.component;

import com.bot.trader.service.MarketDataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TradingRunner implements CommandLineRunner {

    private final MarketDataService marketDataService;

    public TradingRunner(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @Override
    public void run(String... args) throws IOException, InterruptedException {

        marketDataService.createCandles();
    }
}