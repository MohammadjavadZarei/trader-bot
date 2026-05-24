package com.bot.trader.model;

import java.math.BigDecimal;
import java.util.Date;

public record SwingPoint(int index,
                         BigDecimal price,
                         SwingType type,
                         Date date) {
}
