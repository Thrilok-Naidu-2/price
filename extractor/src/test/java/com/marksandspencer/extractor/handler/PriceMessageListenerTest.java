package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.test.util.ReflectionTestUtils;
import com.marksandspencer.extractor.kafka.Listener;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * Created by 897728 on 6/18/2018.
 */


@RunWith(MockitoJUnitRunner.class)
public class PriceMessageListenerTest {


    @InjectMocks
    private Listener priceListner;

    @Mock
    private PriceMessageProcessor processor;

    @Mock
    private Acknowledgment acknowledgment;

    @Mock
    private AbstractPriceMessageHandler priceMessageHandler;

    @Test
    public void shouldHandleOutOfSequencePriceMessage() {
        final String messageFromFile = FileUtils.readFile("I0036_sample.xml");
        final ConsumerRecord record = new ConsumerRecord("I0036", 0, 2L, null, messageFromFile);

        ReflectionTestUtils.setField(priceListner, "priceMessageHandler", priceMessageHandler);

        priceListner.consumeMessage(record, acknowledgment);

        verify(priceMessageHandler, times(1)).handleMessage(record);
    }
}
