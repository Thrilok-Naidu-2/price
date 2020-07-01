package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Message Listener Test")
public class PriceMessageListenerTest {

    @InjectMocks
    private Listener priceListner;

    @Mock
    private PriceMessageProcessor processor;

    @Mock
    private Acknowledgment acknowledgment;

    @Mock
    private PriceMessageHandler priceMessageHandler;

    @Test
    @DisplayName("Should Handle Out Of Sequence Price Message")
    public void shouldHandleOutOfSequencePriceMessage() {
        final String messageFromFile = FileUtils.readFile("I0036_sample.xml");
        final ConsumerRecord record = new ConsumerRecord("I0036", 0, 2L, null, messageFromFile);
        ReflectionTestUtils.setField(priceListner, "priceMessageHandler", priceMessageHandler);
        priceListner.consumeMessage(record, acknowledgment);
        verify(priceMessageHandler, times(1)).handleMessage(record);
    }
}
