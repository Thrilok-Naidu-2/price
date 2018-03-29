package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;

public class UnitOfMeasurePriceExtractorTest extends AbstractPriceExtractorTest {

    @Test
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices(messageTypes));

        expect(PriceFactory.getPriceWithUom(Constant.KGM, true));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithKgmUomWhereUnitTypeCodeIsCwAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesAndBaseUomIsEa(messageTypes));

        expect(PriceFactory.getPriceWithUom(Constant.EA, false));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithEaPrices(messageTypes));

        expect(PriceFactory.getPriceWithUom(Constant.EA, true));

        parseMessage();

        assertActualIsAsExpected();
    }

}
