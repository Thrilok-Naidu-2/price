package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.parser.I0020Parser;
import com.marksandspencer.extractor.parser.PriceExtractor;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class PriceMessageHandlerTest {

	private final PriceExtractor priceExtractor = mock(PriceExtractor.class);

	private final PriceMessageUpdateHandler priceMessageUpdateHandler = mock(PriceMessageUpdateHandler.class);

	private final PriceMessageHandler priceMessageHandler = new PriceMessageHandler();

	private final I0020Parser i0020Parser = mock(I0020Parser.class);

	@Test
	public void shouldParseI0020MessageAndSavePrice() {
		when(priceExtractor.parse(any())).thenReturn(getPrice());
		ReflectionTestUtils.setField(priceMessageHandler , "priceMessageUpdateHandler" , priceMessageUpdateHandler);
		ReflectionTestUtils.setField(priceMessageHandler , "priceExtractor" , priceExtractor);
		priceMessageHandler.processMessage(any());
		verify(priceExtractor, times(1)).parse(any());
		verify(priceMessageUpdateHandler, times(1)).processPrice(any());
	}

	@Test
	public void shouldNotSavePriceInCaseOfemotyPriceFromI0020Message() {
		List<Price> emptyList = Collections.emptyList();
		when(priceExtractor.parse(any())).thenReturn(emptyList);
		ReflectionTestUtils.setField(priceMessageHandler , "priceMessageUpdateHandler" , priceMessageUpdateHandler);
		ReflectionTestUtils.setField(priceMessageHandler , "priceExtractor" , priceExtractor);
		priceMessageHandler.processMessage(any());
		verify(priceExtractor, times(1)).parse(any());
		verify(priceMessageUpdateHandler, times(0)).processPrice(any());
	}

	private List<Price> getPrice() {
		final Price newPrice = PriceFactory.getPriceWithMainChainSite();
		final List<Price> priceList = PriceFactory.getPriceList(newPrice);
		return priceList;
	}
}
