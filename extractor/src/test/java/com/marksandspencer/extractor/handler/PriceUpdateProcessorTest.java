package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceUpdateProcessor;
import com.marksandspencer.extractor.processor.PriceUpdateProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Update Processor Test")
public class PriceUpdateProcessorTest {

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private PriceRepositoryImpl priceRepositoryImpl;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceAssembler priceAssembler;

    @Mock
    private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

    @InjectMocks
    private PriceUpdateProcessor priceUpdateProcessor;

    private List<Price> priceList = Arrays.asList(PriceListPriceFactory.buildPrice());

    private static final String EMPTY_STRING = "";

    private static final String NON_CONTIGUOUS_PRICES_FOUND_MESSAGE = " Non Contiguous prices updated in db ";

    @Test
    @DisplayName("Should Save New Price")
    public void shouldSaveNewPrice() {
        final Price newPrice = PriceListPriceFactory.buildPriceWithoutMergedPriceInfo();
        final Price mergedPrice = PriceListPriceFactory.buildPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(null);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(newPrice);
        when(priceAssembler.createMergedPriceInfoList(newPrice)).thenReturn(mergedPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(priceRepositoryImpl, times(1)).updateHierarchy(mergedPrice);
    }

    @Test
    @DisplayName("Should Update Existing Price For New Hierarchy Type")
    public void shouldUpdateExistingPriceForNewHierarchyType() {
        final Price existingPrice = PriceListPriceFactory.buildPrice();
        final Price newPrice = PriceListPriceFactory.buildPriceWithTprWithoutMergedPriceInfo();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithTpr();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(newPrice);
        when(priceAssembler.createMergedPriceInfoList(newPrice)).thenReturn(mergedPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(mergedPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(priceRepositoryImpl, times(1)).updateHierarchy(mergedPrice);
    }

    @Test
    @DisplayName("Should Update Existing Price For Existing Hierarchy Type")
    public void shouldUpdateExistingPriceForExistingHierarchyType() {
        final Price existingPrice = PriceListPriceFactory.buildPrice();
        List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithTpr();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceHelper.filterExistingPriceByNodeId(existingPrice, mergedPrice)).thenReturn(priceHierarchies);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(mergedPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(mergedPrice);
        when(priceAssembler.createMergedPriceInfoList(mergedPrice)).thenReturn(mergedPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(priceRepositoryImpl, times(1)).removePriceHierarchy(anyString(), anyString());
        verify(priceRepositoryImpl, times(1)).updateHierarchy(mergedPrice);
    }

    @Test
    @DisplayName("Should Update Existing Price Hierarchy For Price With Multiple Hierarchies")
    public void shouldUpdateExistingPriceHierarchyForPriceWithMultipleHierarchies() {
        final Price existingPrice = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
        final Price newPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecordsWithoutMergedPriceInfo();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();
        when(priceRepository.findByProductId(existingPrice.getProductId())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(mergedPrice, existingPrice)).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice)).thenReturn(newPrice);
        final PriceHierarchy existingPriceListPriceHierarchy = existingPrice.getPriceHierarchies().get(0);
        when(priceHelper.filterExistingPriceByNodeId(existingPrice, mergedPrice)).thenReturn(Arrays.asList(existingPriceListPriceHierarchy));
        final Price expected = MultipleHierarchyPriceFactory.getUpdatedPriceListAndOrganisationPrice();
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(mergedPrice, expected);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(mergedPrice, existingPriceListPriceHierarchy, existingPriceListPriceHierarchy.getLastUpdated())).thenReturn(expected);
        priceUpdateProcessor.processPrice(Arrays.asList(mergedPrice), PriceValues.MESSAGE_ID_2019, PriceValues.IDOC_NUMBER);
        verify(priceRepositoryImpl, times(1)).removePriceHierarchy(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST);
        verify(priceRepositoryImpl, times(1)).updateHierarchy(expected);
    }

    @Test
    @DisplayName("Should Update Existing Price Hierarchy For Price Merged Dates")
    public void shouldUpdateExistingPriceHierarchyForPriceMergedDates() {
        final Price existingPrice = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
        final Price newPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecordsWithoutMergedPriceInfo();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();
        when(priceRepository.findByProductId(existingPrice.getProductId())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(mergedPrice, existingPrice)).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice)).thenReturn(newPrice);
        // when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(mergedPrice, PriceValues.MESSAGE_ID_2019)).thenReturn(mergedPrice);
        final PriceHierarchy existingPriceListPriceHierarchy = existingPrice.getPriceHierarchies().get(0);
        when(priceHelper.filterExistingPriceByNodeId(existingPrice, mergedPrice)).thenReturn(Arrays.asList(existingPriceListPriceHierarchy));
        final Price expected = MultipleHierarchyPriceFactory.getUpdatedPriceListAndOrganisationPrice();
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(mergedPrice, expected);
        // when(priceAssembler.createMergedPriceInfoList(any()).thenReturn(expected);
        // when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(mergedPrice, existingPriceListPriceHierarchy, PriceValues.MESSAGE_ID_2019)).thenReturn(expected);
        priceUpdateProcessor.processPrice(Arrays.asList(mergedPrice), PriceValues.MESSAGE_ID_2019, PriceValues.IDOC_NUMBER_0000001688445940);
        verify(priceRepositoryImpl, times(1)).removePriceHierarchy(PriceValues.ARTICLE_NUMBER, PriceValues.NODE_ID_PRICE_LIST);
        verify(priceRepositoryImpl, times(1)).updateHierarchy(expected);
    }

    @Test
    @Disabled
    @DisplayName("Should Invoke Oos Processor For Out Of Sequence Message")
    public void shouldInvokeOosProcessorForOutOfSequenceMessage() {
        final Price existingPrice = PriceListPriceFactory.buildPrice();
        final Price newPrice = PriceListPriceFactory.buildPriceWithTprWithoutMergedPriceInfo();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithTpr();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(false);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(newPrice);
        when(priceAssembler.createMergedPriceInfoList(newPrice)).thenReturn(mergedPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(mergedPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(outOfSequencePriceUpdateProcessor, times(1)).processOutOfSequencePrices(any(), any());
    }

    @Test
    @DisplayName("Should Not Process Oos Brand New Product Through Oos Processor")
    public void shouldNotProcessOosBrandNewProductThroughOosProcessor() {
        final Price existingPrice = PriceListPriceFactory.buildPrice();
        final Price newPrice = PriceListPriceFactory.buildOosBrandNewProduct();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(newPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(any());
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(any(), any());
    }

    @Test
    @DisplayName("Should Log Non Contiguous Prices")
    public void shouldLogNonContiguousPrices() {
        final Price existingprice = PriceListPriceFactory.buildPrice();
        List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
        final Price mergedNonContiguousPrice = PriceListPriceFactory.buildNonContiguousPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingprice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceHelper.filterExistingPriceByNodeId(existingprice, mergedNonContiguousPrice)).thenReturn(priceHierarchies);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(mergedNonContiguousPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(mergedNonContiguousPrice);
        when(priceAssembler.createMergedPriceInfoList(mergedNonContiguousPrice)).thenReturn(mergedNonContiguousPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(priceHelper, times(1)).logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPastPriceInfo(), PriceHierarchyFactory.buildCurrentPriceInfo());
    }

    @Test
    @DisplayName("Should Not Log Contiguous Prices")
    public void shouldNotLogContiguousPrices() {
        final Price existingprice = PriceListPriceFactory.buildPrice();
        List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
        final Price mergedContiguousPrice = PriceListPriceFactory.buildContiguousPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingprice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceHelper.filterExistingPriceByNodeId(existingprice, mergedContiguousPrice)).thenReturn(priceHierarchies);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(mergedContiguousPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(mergedContiguousPrice);
        when(priceAssembler.createMergedPriceInfoList(mergedContiguousPrice)).thenReturn(mergedContiguousPrice);
        priceUpdateProcessor.processPrice(priceList, EMPTY_STRING, EMPTY_STRING);
        verify(priceHelper, times(0)).logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPastPriceInfo(), PriceHierarchyFactory.buildCurrentPriceInfo());
    }
}
