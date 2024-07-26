package com.marksandspencer.extractor.exception;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.jupiter.api.Assertions;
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

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Created by 897728 on 6/26/2018.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataAccessExceptionTest {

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

    private String collectionName = "Price_v14";

    @Test
    @Disabled("Disabled test")
    public void shouldSaveOutOfSequencePriceWithOutPriceHierarchy() {

        DataAccessException ex = Assertions.assertThrows(DataAccessException.class, () -> {
            final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
            final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
            final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
            final ReconciliationData reconciliationData = OutOfSequencePriceFactory.buildReconciliationData();

            when(priceHelper.filterExistingPriceByNodeId(any(), any())).thenReturn(Collections.emptyList());
            when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(updatedPrice);
            when(priceAssembler.createMergedPriceInfoList(any(), any())).thenReturn(updatedPrice);
            when(mongoTemplate.getCollection(any())).thenThrow(DataAccessException.class);

            ReflectionTestUtils.setField(priceRepositoryImpl, "collectionName", collectionName);
            ReflectionTestUtils.setField(outOfSequencePriceProcessor, "priceRepositoryImpl", priceRepositoryImpl);

            outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, reconciliationData);

        });

        Assertions.assertTrue(ex.getMessage().contains("Exception while updating price"));


    }
}
