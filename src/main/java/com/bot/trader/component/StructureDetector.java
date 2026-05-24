package com.bot.trader.component;

import com.bot.trader.model.StructurePoint;
import com.bot.trader.model.StructureType;
import com.bot.trader.model.SwingPoint;
import com.bot.trader.model.SwingType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class StructureDetector {
    public List<StructurePoint> detect(
            List<SwingPoint> swings
    ) {

        List<StructurePoint> result = new ArrayList<>();

        SwingPoint previousHigh = null;
        SwingPoint previousLow = null;

        for (SwingPoint current : swings) {

            if (current.type() == SwingType.HIGH) {

                if (previousHigh != null) {

                    int cmp = current.price()
                            .compareTo(previousHigh.price());

                    if (cmp > 0) {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.HH,
                                        current.date()
                                )
                        );

                    } else if (cmp < 0) {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.LH,
                                        current.date()
                                )
                        );

                    } else {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.EQH,
                                        current.date()
                                )
                        );
                    }
                }

                previousHigh = current;

            } else if (current.type() == SwingType.LOW) {

                if (previousLow != null) {

                    int cmp = current.price()
                            .compareTo(previousLow.price());

                    if (cmp > 0) {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.HL,
                                        current.date()
                                )
                        );

                    } else if (cmp < 0) {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.LL,
                                        current.date()
                                )
                        );

                    } else {

                        result.add(
                                new StructurePoint(
                                        current.price(),
                                        StructureType.EQL,
                                        current.date()
                                )
                        );
                    }
                }

                previousLow = current;
            }
        }

        return result;
    }
}
