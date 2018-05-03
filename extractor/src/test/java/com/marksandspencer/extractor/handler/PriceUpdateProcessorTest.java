package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.OutOfSequenceOffsetFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import com.marksandspencer.extractor.processor.PriceUpdateProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Value;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PriceUpdateProcessorTest {

	@Value("${kafka.topics.i0020}")
	private static String TOPIC_I0020;

	private static String OFFSET = "0";

	@Mock
	private PriceRepository priceRepository;

	@Mock
	private PriceRepositoryImpl priceRepositoryImpl;

	@Mock
	private PriceHelper priceHelper;

	@Mock
	private PriceAssembler priceAssembler;

	@Mock
	private OutOfSequenceOffsetFactory outOfSequenceOffsetFactory;

	@InjectMocks
	private PriceUpdateProcessor priceUpdateProcessor;

	private List<Price> priceList = Arrays.asList(PriceListPriceFactory.buildPrice());

	private static final String EMPTY_STRING = "";

	@Test
	public void shouldSaveNewPrice() {
		final Price newPrice = PriceListPriceFactory.buildPrice();
		when(priceRepository.findByProductId(anyString())).thenReturn(null);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
		when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
		when(outOfSequenceOffsetFactory.getOutOfSequenceOffset(any())).thenReturn(null);
		priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING);
		verify(priceRepository, times(1)).save(newPrice);
	}

	@Test
	public void shouldUpdateExistingPriceForNewHierarchyType() {
		final Price existingPrice = PriceListPriceFactory.buildPrice();
		final Price newPrice = PriceListPriceFactory.buildPriceWithMarkdown();

		when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
		when(outOfSequenceOffsetFactory.getOutOfSequenceOffset(any())).thenReturn(null);

		when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
		when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any(), any())).thenReturn(newPrice);

		priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING);

		verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
	}

	@Test
	public void shouldUpdateExistingPriceForExistingHierarchyType() {
		final Price existingPrice = PriceListPriceFactory.buildPrice();
		List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
		final Price newPrice = PriceListPriceFactory.buildPriceWithMarkdown();

		when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
		when(outOfSequenceOffsetFactory.getOutOfSequenceOffset(any())).thenReturn(null);

		when(priceHelper.filterExistingPriceByNodeId(existingPrice, newPrice)).thenReturn(priceHierarchies);
		when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
		when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any(), any())).thenReturn(newPrice);

		priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING);

		verify(priceRepositoryImpl, times(1)).removePriceHierarchy(anyString(), anyString());
		verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
	}

	@Test
	public void shouldUpdateExistingPriceHierarchyForPriceWithMultipleHierarchies() {
		final Price existingPrice = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
		final Price newPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();

		when(priceRepository.findByProductId(existingPrice.getProductId())).thenReturn(existingPrice);
		when(priceHelper.checkPriceIsLatest(newPrice, existingPrice)).thenReturn(true);
		when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice, PriceValues.MESSAGE_ID_2019)).thenReturn(newPrice);

		final PriceHierarchy existingPriceListPriceHierarchy = existingPrice.getPriceHierarchies().get(0);
		when(priceHelper.filterExistingPriceByNodeId(existingPrice, newPrice)).thenReturn(Arrays.asList(existingPriceListPriceHierarchy));

		final Price expected = MultipleHierarchyPriceFactory.getUpdatedPriceListAndOrganisationPrice();
		when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(newPrice, PriceValues.CREATED_TIMESTAMP_START_OF_2018, existingPriceListPriceHierarchy, PriceValues.MESSAGE_ID_2019)).thenReturn(expected);

		priceUpdateProcessor.processPrice(Arrays.asList(newPrice), PriceValues.MESSAGE_ID_2019, TOPIC_I0020, OFFSET);

		verify(priceRepositoryImpl, times(1)).removePriceHierarchy(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST);
		verify(priceRepositoryImpl, times(1)).updateHierarchy(expected);
	}
}
