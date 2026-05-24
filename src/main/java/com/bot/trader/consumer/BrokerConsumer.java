package com.bot.trader.consumer;

import java.io.IOException;

public interface BrokerConsumer {

    Object getData() throws IOException, InterruptedException;

}
