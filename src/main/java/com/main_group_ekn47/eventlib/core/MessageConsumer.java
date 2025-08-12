package com.main_group_ekn47.eventlib.core;

public interface MessageConsumer {
    void consume(String topic, String eventName, String payload);
}