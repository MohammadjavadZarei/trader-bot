package com.bot.trader.consumer;


import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;


import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class BinanceConsumer implements BrokerConsumer{//todo : implement provider switching
    @Override
    public Object getData() throws IOException, InterruptedException { //todo : change inputs for dynamic signs and timeframes and limits
        HttpClient client = HttpClient.newHttpClient();
        String url = UriComponentsBuilder
                .fromUriString("https://api.binance.com/api/v3/klines")
                .queryParam("symbol", "BTCUSDT")
                .queryParam("interval", "1h")
                .queryParam("limit", 200)
                .toUriString();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        return client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).body();
    }
}
