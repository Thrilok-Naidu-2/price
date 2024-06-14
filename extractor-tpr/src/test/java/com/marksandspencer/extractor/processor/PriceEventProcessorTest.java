package com.marksandspencer.extractor.processor;


import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.event.MongoEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.utils.PriceMessageCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PriceEventProcessorTest {


    @Mock
    protected KafkaMessageSender kafkaMessageSender;

    @Mock
    protected ApplicationConfig applicationConfig;

    @Mock
    protected PriceRepository priceRepository;

    @InjectMocks
    protected PriceEventProcessor priceEventProcessor;

    @Test
    @DisplayName("Test case to verify PriceEventProcessor.publishEvent is working as expected")
    public void testPublishEvent() throws Exception {

        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(false)));
        when(applicationConfig.getCollectionName()).thenReturn("retail-collection");
        when(applicationConfig.getDatabase()).thenReturn("test-db");
        priceEventProcessor.publishEvent(anyString());
        verify(priceRepository, Mockito.times(1)).findByProductId(any(String.class));
        verify(kafkaMessageSender, Mockito.times(1)).sendMessage(any(MongoEvent.class));

    }

    @Test
    @DisplayName("Test case to verify PriceEventProcessor.publishEvent throws exception")
    public void testPublishEventExceptionHandling() throws Exception {
        Logger testLogger = (Logger) LoggerFactory.getLogger(PriceEventProcessor.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        testLogger.addAppender(listAppender);

        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(false)));
        when(applicationConfig.getCollectionName()).thenReturn("retail-collection");
        when(applicationConfig.getDatabase()).thenReturn("test-db");
        when(kafkaMessageSender.sendMessage(any(MongoEvent.class))).thenThrow(new Exception("Kafka processing failed for event"));
        priceEventProcessor.publishEvent(anyString());
        verify(priceRepository, Mockito.times(1)).findByProductId(any(String.class));
        verify(kafkaMessageSender, Mockito.times(1)).sendMessage(any(MongoEvent.class));

        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("Exception in generating and producing event ", logsList.get(0).getFormattedMessage());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());


    }


}
