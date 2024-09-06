package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import com.mongodb.client.MongoCollection;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * Created by 897728 on 6/14/2018.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class OutOfSequencePriceProcessorTest {
    @Mock
    private PriceRepository priceRepository;

    @InjectMocks
    private PriceRepositoryImpl priceRepositoryImpl;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceAssembler priceAssembler;

    @InjectMocks
    private OutOfSequencePriceProcessor outOfSequencePriceProcessor;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private MongoCollection mongoCollection;

    private String collectionName = "Price_v14";

    private Price existingPrice;

    private Price updatedPrice;

    private Price newPrice;

    private ReconciliationData reconciliationData;

    @Test
    public void shouldSaveOutOfSequencePriceWithPriceHierarchy() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));

        List<PriceHierarchy> priceHierarchyList  =  new ArrayList<PriceHierarchy>(1);
        priceHierarchyList.add(priceHierarchy);

        when(priceHelper.filterExistingPriceByNodeId(any(), any())).thenReturn(priceHierarchyList);
        initializeOutOfSequencePriceProcessor();

        outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, reconciliationData);
        verify(mongoTemplate, never()).getCollection(collectionName);
    }

    @Test
    @Disabled("Disabled test")
    public void shouldSaveOutOfSequencePriceWithOutPriceHierarchy() {
        initializeOutOfSequencePriceProcessor();
        when(priceAssembler.createMergedPriceInfoList(any(), any())).thenReturn(updatedPrice);
        when(mongoTemplate.getCollection(any())).thenReturn(mongoCollection);
        outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, reconciliationData);
        verify(mongoTemplate, times(1)).getCollection(collectionName);
    }

    private void initializeOutOfSequencePriceProcessor() {
        newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        reconciliationData = OutOfSequencePriceFactory.buildReconciliationData();

        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(updatedPrice);
        ReflectionTestUtils.setField(priceRepositoryImpl, "collectionName", collectionName);
        ReflectionTestUtils.setField(outOfSequencePriceProcessor, "priceRepositoryImpl", priceRepositoryImpl);
    }


}