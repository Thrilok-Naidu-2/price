package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.KafkaEventMessage;



public interface MessageParser<T extends KafkaEventMessage> {
    void parseandsaveeventmessage(T message);
}