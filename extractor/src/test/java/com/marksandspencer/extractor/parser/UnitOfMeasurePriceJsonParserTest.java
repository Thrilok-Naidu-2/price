package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.assembler.json.I2789MessageAssembly;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;


@Disabled
@MockitoSettings(strictness = Strictness.LENIENT) //TODO Refactor the tests so as to remove the 'LINIENT' strictness
public class UnitOfMeasurePriceJsonParserTest extends AbstractRetailPriceJsonParserTest {

    private final I2789MessageAssembly i2789MessageAssembly = new I2789MessageAssembly();

    @Test
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithKgmPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithInactiveEaUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithInactiveEaPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithActiveKgmUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct());

        expect(PriceFactory.getPriceWithUomWithAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }


    @Test
    public void shouldReturnPriceWithInactiveKgmUomWhenBaseUomIsEaForNonCatchweightProduct() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, false, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithEaPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaAndKgmUom() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER1));

        expect(PriceFactory.getPriceWithEaAndKgmUoms(PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }


    @Test
    public void shouldReturnPriceWithEaAndKgmUomForCatchweightProduct() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithKgmAndEaPricesForCatchweight(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        expect(PriceFactory.getPriceWithEaAndKgmUomsForCatchweightProduct());

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithLtrUom() throws Exception {
        usingMessage(i2789MessageAssembly.assembleDataWithLtrPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.LTR, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    //    @Test
    //    public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsNull() throws Exception {
    //        usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePrice());
    //
    //        expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
    //
    //        parseMessage();
    //
    //        assertActualIsAsExpected();
    //    }
    //
    //    @Test
    //    public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsEmpty() throws Exception {
    //        usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePriceWithEmptyValues());
    //
    //        expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
    //
    //        parseMessage();
    //
    //        assertActualIsAsExpected();
    //    }
    //
    //
    //
    //    @Test
    //    public void shouldConsiderProductAsNonCatchweightWhenCatchweightProductDoesNotExistInCache() throws Exception {
    //        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER));
    //
    //        expect(PriceFactory.getPriceWithEaAndKgmUoms(PriceValues.ARTICLE_NUMBER));
    //
    //        parseMessage();
    //
    //        assertActualIsAsExpected();
    //
    //    }


}
