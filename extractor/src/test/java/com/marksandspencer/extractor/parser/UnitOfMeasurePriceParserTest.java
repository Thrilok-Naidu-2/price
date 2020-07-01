package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Unit Of Measure Price Parser Test")
public class UnitOfMeasurePriceParserTest extends AbstractRetailPriceParserTest {

    private final I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    @Test
    @DisplayName("Should Return Price With Kgm Uom")
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices());
        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER1));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Inactive Ea Uom When Base Uom Is Ea For Catchweight Product")
    public void shouldReturnPriceWithInactiveEaUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithInactiveEaPrices());
        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Active Kgm Uom When Base Uom Is Ea For Catchweight Product")
    public void shouldReturnPriceWithActiveKgmUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct());
        expect(PriceFactory.getPriceWithUomWithAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Inactive Kgm Uom When Base Uom Is Ea For Non Catchweight Product")
    public void shouldReturnPriceWithInactiveKgmUomWhenBaseUomIsEaForNonCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct());
        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, false, PriceValues.ARTICLE_NUMBER1));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Ea Uom")
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithEaPrices());
        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true, PriceValues.ARTICLE_NUMBER1));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Ea And Kgm Uom")
    public void shouldReturnPriceWithEaAndKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER1));
        expect(PriceFactory.getPriceWithEaAndKgmUoms(PriceValues.ARTICLE_NUMBER1));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Ea And Kgm Uom For Catchweight Product")
    public void shouldReturnPriceWithEaAndKgmUomForCatchweightProduct() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        expect(PriceFactory.getPriceWithEaAndKgmUomsForCatchweightProduct());
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price With Ltr Uom")
    public void shouldReturnPriceWithLtrUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithLtrPrices());
        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.LTR, true, PriceValues.ARTICLE_NUMBER1));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Average Price As Not Defined For Catchweight Product When Any Of The Input Value Is Null")
    public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsNull() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePrice());
        expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Average Price As Not Defined For Catchweight Product When Any Of The Input Value Is Empty")
    public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsEmpty() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePriceWithEmptyValues());
        expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePrice(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Consider Product As Non Catchweight When Catchweight Product Does Not Exist In Cache")
    public void shouldConsiderProductAsNonCatchweightWhenCatchweightProductDoesNotExistInCache() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER));
        expect(PriceFactory.getPriceWithEaAndKgmUoms(PriceValues.ARTICLE_NUMBER));
        parseMessage();
        assertActualIsAsExpected();
    }
}
