package com.bot.trader.component;

import com.bot.trader.model.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Component
public class BOS_CHOCH_Detector {

    public List<Signal> analyze(List<Candle> candles,
                                    List<SwingPoint> swings,
                                    List<StructurePoint> structures) {

        List<Signal> signals = new ArrayList<>();

        // We need at least two historical structure points to identify a transition state
        if (structures.size() < 2) {
            return signals;
        }

        // Iterate through your structure points to detect transitions
        for (int i = 1; i < structures.size(); i++) {
            StructurePoint prev = structures.get(i - 1);
            StructurePoint current = structures.get(i);

            StructureType prevType = prev.structureType();
            StructureType currType = current.structureType();

            // Use the timestamp of the current confirming structure point
            Date signalDate = new Date(current.date().getTime());

            // ==========================================
            // 🚀 BULLISH TRANSITIONS (BOS vs CHoCH)
            // ==========================================
            if (isBullishStructure(currType)) {

                if (isBearishStructure(prevType)) {
                    // Flipped from Bearish (LH/LL) to Bullish (HH/HL) -> Reversal
                    signals.add(new Signal(SignalType.CHOCH_BULLISH, signalDate));
                }
                else if (currType == StructureType.HH && prevType == StructureType.HH) {
                    // Continuation of highs -> Trend Extension
                    signals.add(new Signal(SignalType.BOS_BULLISH, signalDate));
                }
                else if (currType == StructureType.HH && prevType == StructureType.HL) {
                    // Standard structural continuation sequence (Low -> High break)
                    signals.add(new Signal(SignalType.BOS_BULLISH, signalDate));
                }
            }

            // ==========================================
            // 📉 BEARISH TRANSITIONS (BOS vs CHoCH)
            // ==========================================
            else if (isBearishStructure(currType)) {

                if (isBullishStructure(prevType)) {
                    // Flipped from Bullish (HH/HL) to Bearish (LH/LL) -> Reversal
                    signals.add(new Signal(SignalType.CHOCH_BEARISH, signalDate));
                }
                else if (currType == StructureType.LL && prevType == StructureType.LL) {
                    // Continuation of lows -> Trend Extension
                    signals.add(new Signal(SignalType.BOS_BEARISH, signalDate));
                }
                else if (currType == StructureType.LL && prevType == StructureType.LH) {
                    // Standard structural continuation sequence (High -> Low break)
                    signals.add(new Signal(SignalType.BOS_BEARISH, signalDate));
                }
            }
        }

        return signals;
    }

    private boolean isBullishStructure(StructureType type) {
        return type == StructureType.HH || type == StructureType.HL;
    }

    private boolean isBearishStructure(StructureType type) {
        return type == StructureType.LH || type == StructureType.LL;
    }
}