package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;

public class UnitOfMeasurePriceExtractorTest extends AbstractPriceExtractorTest {

    private static final Price PRICE_KGM = PriceFactory.getPriceWithUom(Constant.KGM, true);

    private static final Price PRICE_EA = PriceFactory.getPriceWithUom(Constant.EA, true);

    private static final Price PRICE_INACTIVE_EA = PriceFactory.getPriceWithUom(Constant.EA, false);

    @Test
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices(messageTypes));

        expect(PRICE_KGM);

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithKgmUomWhereUnitTypeCodeIsCwAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesAndBaseUomIsEa(messageTypes));

        expect(PRICE_INACTIVE_EA);

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithEaPrices(messageTypes));

        expect(PRICE_EA);

        parseMessage();

        assertActualIsAsExpected();
    }

}
