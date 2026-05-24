package com.bot.trader.model;

import java.util.Date;

public record Signal(SignalType signalType,
                     Date date) {
}
