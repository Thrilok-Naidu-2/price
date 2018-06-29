package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import com.mongodb.DBCollection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;


/**
 * Created by 897728 on 6/14/2018.
 */
@RunWith(MockitoJUnitRunner.class)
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
    private DBCollection dbCollection;

    private String collectionName = "Price_v14";


    @Test
    public void shouldSaveOutOfSequencePriceWithPriceHierarchy() {
        final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildMulticurrencyOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.CURRENCY_EUR,
                Arrays.asList(new PriceInfoBuilder().build()), Arrays.asList(new PriceInfoBuilder().isMulticurrencyPrice().build()));

        List<PriceHierarchy> priceHierarchyList  =  new ArrayList<PriceHierarchy>();
        priceHierarchyList.add(priceHierarchy);
        //  final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        when(priceHelper.filterExistingPriceByNodeId(existingPrice, updatedPrice)).thenReturn(priceHierarchyList);
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(updatedPrice);
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
        when(mongoTemplate.getCollection(any())).thenReturn(dbCollection);

        ReflectionTestUtils.setField(priceRepositoryImpl, "collectionName", collectionName);
        ReflectionTestUtils.setField(outOfSequencePriceProcessor, "priceRepositoryImpl", priceRepositoryImpl);

        outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, "");
        verify(mongoTemplate, atLeastOnce()).getCollection(collectionName);
    }

    @Test
    public void shouldSaveOutOfSequencePriceWithOutPriceHierarchy() {

       // final  String collectionName = "Price_v14";
        final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();

        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(updatedPrice);
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
        when(mongoTemplate.getCollection(any())).thenReturn(dbCollection);


        ReflectionTestUtils.setField(priceRepositoryImpl, "collectionName", collectionName);
        ReflectionTestUtils.setField(outOfSequencePriceProcessor, "priceRepositoryImpl", priceRepositoryImpl);



        outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, "");
        //verify(priceRepositoryImpl, times(1)).updateHierarchy(updatedPrice);
        verify(mongoTemplate, times(1)).getCollection(collectionName);
        //verify(dbCollection, times(1)).update(isA(BasicDBObject.class), isA(BasicDBObject.class), false, true);

    }

}
