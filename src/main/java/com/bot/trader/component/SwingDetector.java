package com.bot.trader.component;

import com.bot.trader.model.Candle;
import com.bot.trader.model.SwingPoint;
import com.bot.trader.model.SwingType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class SwingDetector {

    public List<SwingPoint> detect(List<Candle> candles) {

        List<SwingPoint> swings = new ArrayList<>();

        int strength = 5;

        for (int i = strength; i < candles.size() - strength; i++) {

            Candle current = candles.get(i);

            if (isSwingHigh(candles, i, strength)) {

                swings.add(
                        new SwingPoint(
                                i,
                                current.high(),
                                SwingType.HIGH,
                                new Date(current.openTime())
                        )
                );
            }

            else if (isSwingLow(candles, i, strength)) {

                swings.add(
                        new SwingPoint(
                                i,
                                current.low(),
                                SwingType.LOW,
                                new Date(current.openTime())
                        )
                );
            }
        }

        return swings;
    }

    private boolean isSwingLow(List<Candle> candles, int index, int strength) {

        BigDecimal currentLow = candles.get(index).low();

        for (int i = 1; i <= strength; i++) {

            // left
            if (currentLow.compareTo(candles.get(index - i).low()) >= 0) {
                return false;
            }

            // right
            if (currentLow.compareTo(candles.get(index + i).low()) >= 0) {
                return false;
            }
        }

        return true;
    }
    private boolean isSwingHigh(List<Candle> candles, int index, int strength) {

        BigDecimal currentHigh = candles.get(index).high();

        for (int i = 1; i <= strength; i++) {

            // left
            if (currentHigh.compareTo(candles.get(index - i).high()) <= 0) {
                return false;
            }

            // right
            if (currentHigh.compareTo(candles.get(index + i).high()) <= 0) {
                return false;
            }
        }

        return true;
    }
}
