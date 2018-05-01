package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import org.junit.Test;

public class UnitOfMeasurePriceParserTest extends AbstractRetailPriceParserTest {

    private final I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    @Test
    public void shouldReturnPriceWithKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices(messageTypes));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithInactiveEaUomWhereUnitTypeCodeIsCwAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithInactiveEaPrices(messageTypes));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithActiveKgmUomWhereUnitTypeCodeIsCwAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithUnitTypeCode(messageTypes, PriceEnums.UnitTypeCode.CW));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithInactiveKgmUomWhereUnitTypeCodeIsSlAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithUnitTypeCode(messageTypes, PriceEnums.UnitTypeCode.SL));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, false));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithInactiveKgmUomWhereUnitTypeCodeIsNotDefinedAndBaseUomIsEa() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithUnitTypeCode(messageTypes, PriceEnums.UnitTypeCode.NOT_DEFINED));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, false));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithEaPrices(messageTypes));

        expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true));

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceWithEaAndKgmUom() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(messageTypes));

        expect(PriceFactory.getPriceWithEaAndKgmUoms());

        parseMessage();

        assertActualIsAsExpected();
    }

}
