package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.parser.PriceParserFactory;
import com.marksandspencer.extractor.processor.AbstractPriceUpdateProcessor;
import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.extractor.unmarshaller.PriceMessageUnmarshaller;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import com.marksandspencer.extractor.parser.RetailPriceParser;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collections;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.isA;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * Created by 897728 on 6/18/2018.
 */


@RunWith(MockitoJUnitRunner.class)
public class OutOfSequencePriceMessageHandlerTest {


    @Mock
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;


    @InjectMocks
    private PriceMessageUnmarshaller unmarshaller;

    @InjectMocks
    private PriceMessageProcessor processor;

    @InjectMocks
    private OutOfSequencePriceMessageHandler outOfSequencePriceMessageHandler;

    @Mock
    private ProcessorUtils processorUtils;

    @InjectMocks
    private PriceParserFactory priceParserFactory;

    @Mock
    private AbstractPriceUpdateProcessor priceUpdateProcessor;

    @Mock
    private RetailPriceParser retailPriceParser;

    @Test
    public void shouldHandleOutOfSequencePriceMessage() {
        final String messageFromFile = FileUtils.readFile("I0036_sample.xml");
        final ConsumerRecord record = new ConsumerRecord("I0036", 0, 2L, null, messageFromFile);
        OutOfSequenceOffset outOfSequenceOffset =  new OutOfSequenceOffset();
        List<String> offsets = new ArrayList<>();
        offsets.add("1");
        offsets.add("2");
        offsets.add("3");
        outOfSequenceOffset.setOffset(offsets);
        List<Price> priceList = Collections.emptyList();
        Map<String, Class> messageClasses = new HashMap<>();
        messageClasses.put("I0036", I0036Message.class);
        String  i0036Topic = "I0036";

        ReflectionTestUtils.setField(priceParserFactory, "i0036Topic", i0036Topic);
        ReflectionTestUtils.setField(processor, "priceParserFactory", priceParserFactory);
        ReflectionTestUtils.setField(processor, "priceUpdateProcessor",  priceUpdateProcessor);
        ReflectionTestUtils.setField(unmarshaller, "messageClasses", messageClasses);
        ReflectionTestUtils.setField(processor, "unmarshaller", unmarshaller);
        ReflectionTestUtils.setField(outOfSequencePriceMessageHandler, "processor", processor);

        when(processorUtils.isMessageOnTopicToProcess(isA(PriceMessage.class), isA(String.class))).thenReturn(true);
        when(outOfSequenceOffsetRepository.save(isA(OutOfSequenceOffset.class))).thenReturn(outOfSequenceOffset);
        when(outOfSequenceOffsetRepository.findOne(anyString())).thenReturn(outOfSequenceOffset);
        when(retailPriceParser.parse(isA(PriceMessage.class))).thenReturn(priceList);

        outOfSequencePriceMessageHandler.handleMessage(record);

        verify(outOfSequenceOffsetRepository, times(1)).save(isA(OutOfSequenceOffset.class));

    }
}
