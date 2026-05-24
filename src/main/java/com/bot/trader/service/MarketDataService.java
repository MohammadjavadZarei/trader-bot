package com.bot.trader.service;

import java.io.IOException;

public interface MarketDataService {

    void createCandles() throws IOException, InterruptedException;
}
