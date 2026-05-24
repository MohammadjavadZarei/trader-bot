package com.bot.trader.model;

import java.math.BigDecimal;
import java.util.Date;

public record StructurePoint(BigDecimal price,
                             StructureType structureType,
                             Date date) {
}
