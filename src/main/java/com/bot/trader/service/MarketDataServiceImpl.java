package com.bot.trader.service;

import com.bot.trader.component.BOS_CHOCH_Detector;
import com.bot.trader.component.StructureDetector;
import com.bot.trader.component.SwingDetector;
import com.bot.trader.consumer.BrokerConsumer;
import com.bot.trader.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class MarketDataServiceImpl implements MarketDataService {

    private final Logger logger = LoggerFactory.getLogger(MarketDataServiceImpl.class);

    @Qualifier("binanceConsumer")
    private final BrokerConsumer brokerConsumer;

    private final SwingDetector swingDetector;

    private final StructureDetector structureDetector;

    private final BOS_CHOCH_Detector bosChochDetector;

    public MarketDataServiceImpl(BrokerConsumer brokerConsumer, SwingDetector swingDetector, StructureDetector structureDetector, BOS_CHOCH_Detector bosChochDetector) {
        this.brokerConsumer = brokerConsumer;
        this.swingDetector = swingDetector;
        this.structureDetector = structureDetector;
        this.bosChochDetector = bosChochDetector;
    }

    @Override
    public void createCandles() throws IOException, InterruptedException {
        Object brokerConsumerData = brokerConsumer.getData();
        ObjectMapper objectMapper = new ObjectMapper();

        List<List<Object>> response = objectMapper.readValue(brokerConsumerData.toString(), new TypeReference<List<List<Object>>>() {
        });
        List<Candle> candles = new ArrayList<>();

        int index = 0;
        for (List<Object> kline : response) {

            candles.add(new Candle(
                    ((Number) kline.get(0)).longValue(),
                    new BigDecimal(kline.get(1).toString()),
                    new BigDecimal(kline.get(2).toString()),
                    new BigDecimal(kline.get(3).toString()),
                    new BigDecimal(kline.get(4).toString()),
                    new BigDecimal(kline.get(5).toString()),
                    index
            ));
            index++;
        }
        List<SwingPoint> swingPoints = swingDetector.detect(candles);
        List<StructurePoint> structurePoints = structureDetector.detect(swingPoints);
        for (int i = 0; i< candles.size() - 1; i++) {

            String direction;

            Candle c = candles.get(i);
            if (c.close().compareTo(c.open()) > 0) {
                direction = "🟢";
            } else {
                direction = "🔴";
            }

            logger.info("{} O:{} H:{} L:{} C:{} TIME:{}" ,
                    direction,
                    c.open(),
                    c.high(),
                    c.low(),
                    c.close(),
                    new Date(c.openTime())
            );
        }
        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        StringBuilder sb3 = new StringBuilder();
        for (SwingPoint swingPoint : swingPoints){
            sb2.append("\n");
            sb2.append(swingPoint);
        }
        logger.info(sb2.toString());
        for (StructurePoint structurePoint : structurePoints){
            sb.append("\n");
            sb.append(structurePoint);
            sb3.append(structurePoint.structureType()).append("->");
        }
        logger.info(sb.toString());

        logger.info(sb3.toString());
        List<Signal> analyzed = bosChochDetector.analyze(candles, swingPoints, structurePoints);
        logger.info(String.valueOf(analyzed.size()));
        for (Signal signal : analyzed){
            logger.info(String.valueOf(signal));
        }
    }
}
