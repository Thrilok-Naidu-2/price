package com.marksandspencer.extractor.component.helper;

import com.marksandspencer.extractor.component.PriceArranger;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceByCurrencyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PriceMergerTest {

    @Mock
    private PriceArranger priceArranger;

    @InjectMocks
    private PriceHelper priceHelper;

    @Test
    public void shouldReplaceOnlyVka0WithOverwritingNonOverlappingFuture() {
        final PriceInfo vkp02018 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2018)
                .validTo(PriceValues.END_OF_2018)
                .build();

        final PriceInfo vkp02019 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2019)
                .validTo(PriceValues.END_OF_2019)
                .build();

        final PriceInfo vkp02020 = new PriceInfoBuilder()
                .validFrom(PriceValues.START_OF_2020)
                .validTo(PriceValues.END_OF_2020)
                .build();

        final PriceInfo vka02018 = new PriceInfoBuilder(vkp02018)
                .isTpr()
                .build();

        final PriceInfo vka02019 = new PriceInfoBuilder(vkp02019)
                .isTpr()
                .build();

        final PriceInfo vka02020 = new PriceInfoBuilder(vkp02020)
                .isTpr()
                .build();

        List<PriceInfo> existingVkp0PriceInfoList = Arrays.asList(vkp02018, vkp02019);
        List<PriceInfo> existingVka0PriceInfoList = Arrays.asList(vka02018, vka02019);
        List<PriceInfo> existingMergedPriceInfoList = Arrays.asList(vka02018, vka02019);

        List<PriceInfo> newVkp0PriceInfoList = Arrays.asList(vkp02018, vkp02020);
        List<PriceInfo> newVka0PriceInfoList = Arrays.asList(vka02018, vka02020);
        List<PriceInfo> newMergedPriceInfoList = Arrays.asList(vka02018, vka02020);

        List<PriceInfo> expectedVkp0PriceInfoList = Arrays.asList(vkp02018, vkp02019, vkp02020);
        List<PriceInfo> expectedVka0PriceInfoList = Arrays.asList(vka02018, vka02020);
        List<PriceInfo> expectedMergedPriceInfoList = Arrays.asList(vka02018, vka02020);

        final List<PriceByCurrency> existingPriceByCurrency = Arrays.asList(PriceByCurrencyFactory.buildPriceByCurrency(existingVkp0PriceInfoList, existingVka0PriceInfoList, existingMergedPriceInfoList));
        final List<PriceByCurrency> newPriceByCurrency = Arrays.asList(PriceByCurrencyFactory.buildPriceByCurrency(newVkp0PriceInfoList, newVka0PriceInfoList, newMergedPriceInfoList));
        final List<PriceByCurrency> expected = Arrays.asList(PriceByCurrencyFactory.buildPriceByCurrency(expectedVkp0PriceInfoList, expectedVka0PriceInfoList, expectedMergedPriceInfoList));

        when(priceArranger.mergePriceInfoLists(existingVkp0PriceInfoList, newVkp0PriceInfoList)).thenReturn(expectedVkp0PriceInfoList);
        //TODO
        when(priceArranger.mergeVka0PriceInfoLists(existingVka0PriceInfoList, newVka0PriceInfoList, PriceValues.CREATED_TIMESTAMP, false, PriceValues.CREATED_TIMESTAMP, new ArrayList<>())).thenReturn(expectedVka0PriceInfoList);

        final List<PriceByCurrency> actual = priceHelper.splitAndMergePriceByCurrencyDates(existingPriceByCurrency, newPriceByCurrency, PriceValues.CREATED_TIMESTAMP, PriceValues.CREATED_TIMESTAMP);

        assertThat(actual, is(expected));
    }

}
