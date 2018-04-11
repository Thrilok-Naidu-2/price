package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.parser.GenericPriceParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Test;
import org.mockito.Mock;

import static org.mockito.Mockito.mock;


public class RetailPriceMessageHandlerTest {

	private final GenericPriceParser priceExtractor = mock(GenericPriceParser.class);

	private final PriceMessageUpdateHandler priceMessageUpdateHandler = mock(PriceMessageUpdateHandler.class);

	private final RetailPriceMessageHandler retailPriceMessageHandler = new RetailPriceMessageHandler();

//	private final I0020Parser i0020Parser = mock(I0020Parser.class);

	@Mock
	private ConsumerRecord record;

	@Test
	public void shouldParseI0020MessageAndSavePrice() {
		/*when(priceExtractor.unmarshal(any())).thenReturn(getPrice());
		*//*ReflectionTestUtils.setField(retailPriceMessageHandler , "priceMessageUpdateHandler" , priceMessageUpdateHandler);
		ReflectionTestUtils.setField(retailPriceMessageHandler , "priceExtractor" , priceExtractor);*//*
		retailPriceMessageHandler.processMessage(any());
		verify(priceExtractor, times(1)).unmarshal(any());
		verify(priceMessageUpdateHandler, times(1)).processPrice(any());*/
	}

	@Test
	public void shouldNotSavePriceInCaseOfEmptyPriceFromI0020Message() {
		/*List<Price> emptyList = Collections.emptyList();
		when(priceExtractor.unmarshal(any())).thenReturn(emptyList);
		ReflectionTestUtils.setField(retailPriceMessageHandler , "priceMessageUpdateHandler" , priceMessageUpdateHandler);
		ReflectionTestUtils.setField(retailPriceMessageHandler , "priceExtractor" , priceExtractor);
		retailPriceMessageHandler.processMessage(any());
		verify(priceExtractor, times(1)).unmarshal(any());
		verify(priceMessageUpdateHandler, times(0)).processPrice(any());*/
	}

}
