package com.marksandspencer.extractor.exception;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.Rule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.rules.ExpectedException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Created by 897728 on 6/26/2018.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Data Access Exception Test")
public class DataAccessExceptionTest {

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

    private String collectionName = "Price_v14";

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Test
    @DisplayName("Should Save Out Of Sequence Price With Out Price Hierarchy")
    public void shouldSaveOutOfSequencePriceWithOutPriceHierarchy() {
        assertThrows(DataAccessException.class, () -> {
            final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
            final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
            final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
            final ReconciliationData reconciliationData = OutOfSequencePriceFactory.buildReconciliationData();
            when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
            when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any())).thenReturn(updatedPrice);
            when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
            when(mongoTemplate.getCollection(any())).thenThrow(DataAccessException.class);
            ReflectionTestUtils.setField(priceRepositoryImpl, "collectionName", collectionName);
            ReflectionTestUtils.setField(outOfSequencePriceProcessor, "priceRepositoryImpl", priceRepositoryImpl);
            outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, reconciliationData);
            expectedEx.expect(DataAccessException.class);
            expectedEx.expectMessage("Exception while updating price");
        });
    }
}
