package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.FilteredPriceEventFactory;
import com.marksandspencer.extractor.factory.price.UnitOfPricePriceFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@TestPropertySource(properties = {"shouldSaveFilteredPrices=true"})

public class UnitOfMeasurePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_KGM_UOM = "sample-price-kgm-uom.xml";

    private static final String FILENAME_PRICES_EA_UOM = "sample-price-ea-uom.xml";

    private static final String FILENAME_PRICES_EA_UOM_ONE = "sample-price-ea-uom1.xml";

    private static final String FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT = "sample-price-kgm-uom-catchweight-product.xml";

    private static final String FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT = "sample-price-ea-uom-catchweight-product.xml";

    private static final String FILENAME_PRICES_EA_UOM_NON_CATCHWEIGHT_PRODUCT_WITH_CW_UNIT_TYPE_CODE = "sample-price-ea-uom-non-catchweight-cw-unit-type-code.xml";

    private static final String FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE = "sample-price-ea-uom-sl-unit-type-code.xml";

    private static final String FILENAME_PRICES_KGM_EA_UOM = "sample-price-ea-and-kgm-uom-cw-unit-type.xml";

    private static final String FILENAME_PRICES_EMPTY_ACTIVE_UOM_AND_PRICED_INACTIVE_UOM = "sample-price-empty-active-uom-priced-inactive-uom.xml";

    private static final String FILENAME_PRICES_LTR_UOM = "sample-price-ltr-uom.xml";

    @Test
    public void shouldSavePriceWithKgmUom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.KGM, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS), PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);

    }


    @Test
    public void shouldSavePriceWithEaUom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);

    }

    @Test
    public void shouldSavePriceWithKgmAndEaUom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_EA_UOM);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithEaAndKgmUoms());

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    @Test
    public void shouldSaveKgmPriceAsActiveForCatchWeightProduct() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUomForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);

    }

    @Test
    public void shouldSaveEaPriceAsInactiveForCatchweightProduct() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, false, PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS), PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        FilteredPriceEvents expected = FilteredPriceEventFactory.buildFilteredPriceEvents();
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);

        assertForFilteredEvents(PriceValues.IDOC_NUMBER, expected);
    }

    @Test
    public void shouldSavePriceWithBaseUomWithUnitTypeCodeSl() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    public void shouldSavePriceWithBaseUomForNonCatchWeightProductWithUnitTypeCodeCw() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_NON_CATCHWEIGHT_PRODUCT_WITH_CW_UNIT_TYPE_CODE);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    public void shouldSavePriceWithEmptyActiveEaUomAndPricedInactiveKgmUom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EMPTY_ACTIVE_UOM_AND_PRICED_INACTIVE_UOM);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.KGM, false, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }


    @Test
    public void shouldSavePricesWithEaUomThenUpdateExistingPriceWithKgmUom() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);

        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUoms(timestampOfFirstMessage, timestampOfSecondMessage));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);

    }

    @Test
    public void shouldSavePricesWithKgmUomThenUpdateExistingPriceWithEaUom() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_ONE);

        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(2, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUoms(timestampOfFirstMessage, timestampOfSecondMessage));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);

    }

    @Test
    public void shouldSavePricesWithKgmUomForCatchweightProductThenUpdateExistingPriceWithEaUom() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);

        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);

    }

    @Test
    public void shouldSavePricesWithKgmAndEaWhenProductChangesToNonCatchweight() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();

        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.NOT_DEFINED.value());

        cacheLoader.refreshProductCatchweightCache();
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForNonCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage));

        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.CATCHWEIGHT.value());

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);

    }

    @Test
    public void shouldMakeKgmActiveWhenProductChangesToNonCatchweightAndCacheNotRefreshed() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();

        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.NOT_DEFINED.value());

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.CATCHWEIGHT.value());

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);

    }

    @Test
    public void shouldSavePricesWithEaAndKgmWhenProductChangesToCatchweight() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM);
        processMessages();

        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.CATCHWEIGHT.value());

        cacheLoader.refreshProductCatchweightCache();

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);
        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUomsForModifiedCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER1));

        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.NOT_DEFINED.value());

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);


    }

    @Test
    public void shouldMakeEaActiveWhenProductChangesToCatchweightAndCacheNotRefreshed() throws Exception {

        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM);
        processMessages();

        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.CATCHWEIGHT.value());
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);
        processMessages();

        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUoms(timestampOfFirstMessage, timestampOfSecondMessage));

        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.NOT_DEFINED.value());

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);


    }


    @Test
    public void shouldSavePriceWithLtrUom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_LTR_UOM);

        processMessages();

        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.LTR, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));

        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);

    }

}
