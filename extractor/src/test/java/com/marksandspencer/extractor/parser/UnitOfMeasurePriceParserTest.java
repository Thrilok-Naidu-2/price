package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import org.junit.Ignore;
import org.junit.Test;

public class UnitOfMeasurePriceParserTest extends AbstractRetailPriceParserTest {

    private final I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    @Test
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithInactiveEaUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithInactiveEaPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    //todo
    public void shouldReturnPriceWithActiveKgmUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct());

        expect(PriceFactory.getPriceWithUomWithAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }


    @Test
    public void shouldReturnPriceWithInactiveKgmUomWhenBaseUomIsEaForNonCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, false, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithEaPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaAndKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER1));

        expect(PriceFactory.getPriceWithEaAndKgmUoms());

        parseMessage();

        assertActualIsAsExpected();
    }


    @Test
    public void shouldReturnPriceWithEaAndKgmUomForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        expect(PriceFactory.getPriceWithEaAndKgmUomsForCatchweightProduct());

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithLtrUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithLtrPrices());

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.LTR, true, PriceValues.ARTICLE_NUMBER1));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    @Ignore
    public void shouldReturnAveragePriceForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomAsEaAndAveragePrice());

        expect(PriceFactory.getPriceWithUomWithAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    @Ignore
        public void shouldThrowErrorWhenCatchweightProductDoesNotExistInCache() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER));

        expect(PriceFactory.getPriceWithUomWithAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

        parseMessage();

        assertActualIsAsExpected();
    }
}
