package com.marksandspencer.extractor.json;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.UnitOfPricePriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Unit Of Measure Price Acceptance Test")
public class UnitOfMeasurePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_KGM_UOM = BASE_DIRECTORY + "/sample-price-kgm-uom.json";

    private static final String FILENAME_PRICES_KGM_UOM_NONCW_TO_CW = BASE_DIRECTORY + "/sample-price-kgm-uom-non-catchweight-to-cw.json";

    private static final String FILENAME_PRICES_EA_UOM = BASE_DIRECTORY + "/sample-price-ea-uom.json";

    private static final String FILENAME_PRICES_EA_UOM_ONE = BASE_DIRECTORY + "/sample-price-ea-uom1.json";

    private static final String FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT = BASE_DIRECTORY + "/sample-price-kgm-uom-catchweight-product.json";

    private static final String FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT = BASE_DIRECTORY + "/sample-price-ea-uom-catchweight-product.json";

    private static final String FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT_NOT_CW = BASE_DIRECTORY + "/sample-price-ea-uom-catchweight-product-not-cw.json";

    private static final String FILENAME_PRICES_EA_UOM_NON_CATCHWEIGHT_PRODUCT = BASE_DIRECTORY + "/sample-price-ea-uom-non-catchweight.json";

    private static final String FILENAME_PRICES_KGM_EA_UOM = BASE_DIRECTORY + "/sample-price-ea-and-kgm-uom-cw-unit-type.json";

    private static final String FILENAME_PRICES_EMPTY_ACTIVE_UOM_AND_PRICED_INACTIVE_UOM = "sample-price-empty-active-uom-priced-inactive-uom.xml";

    private static final String FILENAME_PRICES_LTR_UOM = BASE_DIRECTORY + "/sample-price-ltr-uom.json";

    @Test
    @DisplayName("Should Save Price With Kgm Uom")
    public void shouldSavePriceWithKgmUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.KGM, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS), PriceValues.ARTICLE_NUMBER1));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    @DisplayName("Should Save Price With Ea Uom")
    public void shouldSavePriceWithEaUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    @DisplayName("Should Save Price With Kgm And Ea Uom")
    public void shouldSavePriceWithKgmAndEaUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_EA_UOM);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithEaAndKgmUoms());
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    @Test
    @DisplayName("Should Save Kgm Price As Active For Catch Weight Product")
    public void shouldSaveKgmPriceAsActiveForCatchWeightProduct() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUomForCatchweightProduct(PriceEnums.UnitOfPrice.KGM, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    @Test
    @DisplayName("Should Save Ea Price As Inactive For Catchweight Product")
    public void shouldSaveEaPriceAsInactiveForCatchweightProduct() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, false, PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS), PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    @Test
    @DisplayName("Should Save Price With Base Uom For Non Catch Weight Product")
    public void shouldSavePriceWithBaseUomForNonCatchWeightProduct() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_NON_CATCHWEIGHT_PRODUCT);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    // tODO
    @Disabled
    @Test
    @DisplayName("Should Save Price With Empty Active Ea Uom And Priced Inactive Kgm Uom")
    public void shouldSavePriceWithEmptyActiveEaUomAndPricedInactiveKgmUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EMPTY_ACTIVE_UOM_AND_PRICED_INACTIVE_UOM);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.KGM, false, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    @DisplayName("Should Save Prices With Ea Uom Then Update Existing Price With Kgm Uom")
    public void shouldSavePricesWithEaUomThenUpdateExistingPriceWithKgmUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUoms(timestampOfFirstMessage, timestampOfSecondMessage));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    @DisplayName("Should Save Prices With Kgm Uom Then Update Existing Price With Ea Uom")
    public void shouldSavePricesWithKgmUomThenUpdateExistingPriceWithEaUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_ONE);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(2, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUoms(timestampOfFirstMessage, timestampOfSecondMessage));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    @Test
    @DisplayName("Should Save Prices With Kgm Uom For Catchweight Product Then Update Existing Price With Ea Uom")
    public void shouldSavePricesWithKgmUomForCatchweightProductThenUpdateExistingPriceWithEaUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    @Test
    @DisplayName("Should Save Prices With Kgm And Ea When Product Changes To Non Catchweight")
    public void shouldSavePricesWithKgmAndEaWhenProductChangesToNonCatchweight() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
        processMessages();
        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.NOT_DEFINED.value());
        // cacheLoader.refreshProductCatchweightCache();
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT_NOT_CW);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForNonCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage));
        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.CATCHWEIGHT.value());
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    }

    // @Test
    // public void shouldMakeKgmActiveWhenProductChangesToNonCatchweightAndCacheNotRefreshed() throws Exception {
    // 
    // addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM_CATCHWEIGHT_PRODUCT);
    // processMessages();
    // 
    // modifyCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.NOT_DEFINED.value());
    // 
    // addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_EA_UOM_CATCHWEIGHT_PRODUCT);
    // processMessages();
    // 
    // Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
    // Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
    // expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUomsForCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
    // 
    // revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceEnums.Catchweight.CATCHWEIGHT.value());
    // 
    // assertActualIsExpected(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
    // 
    // }
    @Test
    @DisplayName("Should Save Prices With Ea And Kgm When Product Changes To Catchweight")
    public void shouldSavePricesWithEaAndKgmWhenProductChangesToCatchweight() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM);
        processMessages();
        modifyCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.CATCHWEIGHT.value());
        // cacheLoader.refreshProductCatchweightCache();
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM_NONCW_TO_CW);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUomsForModifiedCatchweightArticle(timestampOfFirstMessage, timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER1));
        revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.NOT_DEFINED.value());
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    // 
    // @Test
    // public void shouldMakeEaActiveWhenProductChangesToCatchweightAndCacheNotRefreshed() throws Exception {
    // 
    // addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM);
    // processMessages();
    // 
    // modifyCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.CATCHWEIGHT.value());
    // addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_KGM_UOM);
    // processMessages();
    // 
    // Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
    // Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
    // expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUoms(timestampOfFirstMessage, timestampOfSecondMessage));
    // 
    // revertModificationOfCatchweightCache(PriceValues.ARTICLE_NUMBER1, PriceEnums.Catchweight.NOT_DEFINED.value());
    // 
    // assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    // 
    // 
    // }
    @Test
    @DisplayName("Should Save Price With Ltr Uom")
    public void shouldSavePriceWithLtrUom() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_LTR_UOM);
        processMessages();
        expect(UnitOfPricePriceFactory.buildPriceWithUom(PriceEnums.UnitOfPrice.LTR, true, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER1));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }
}
