package com.marksandspencer.extractor.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.processor.OutOfSequencePriceUpdateProcessor;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

public class NotOutOfSequenceScenariosTest extends AbstractPriceAcceptanceTest {


	private static final String BASE_DIRECTORY = "outOfSequence";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_NEW_PRODUCT = BASE_DIRECTORY + "/sample-price-out-of-sequence-new-product.xml";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY = BASE_DIRECTORY + "/sample-price-out-of-sequence-message-different-hierarchy.xml";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1 = BASE_DIRECTORY + "/sample-price-out-of-sequence-pricelist1.xml";

	@Mock
	private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

	private final Map<String, List<String>> messages = new HashMap<>();


	@Before
	public void setup() throws Exception {
		mockPriceData();
	}


	@Test
	public void shouldNotProcessBrandNewProductAsOOS() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_NEW_PRODUCT);
		processMessages();
		verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(anyObject(), anyObject());
	}

	@Test
	public void shouldNotProcessProductWithNewNodeIdAsOOS() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY);
		processMessages();
		verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(anyObject(), anyObject());
	}

	@Test
	public void shouldNotProcessProductWithNodeIdWithFutureTimestampAsOOS() throws Exception {
		addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1);
		processMessages();
		verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(anyObject(), anyObject());
	}

	private void mockPriceData() {
		Price price = OutOfSequencePriceFactory.buildExistingPrice();
		priceRepository.save(price);
	}
}
