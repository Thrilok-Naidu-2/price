package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Retail Price Json Parser Test")
public class RetailPriceJsonParserTest extends AbstractRetailPriceParserTest {

    private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    @Test
    @DisplayName("Should Return Price For Organisation Message")
    public void shouldReturnPriceForOrganisationMessage() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationData());
        expect(OrganisationPriceFactory.buildPriceWithoutMergedPriceInfo());
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Prices For Price List Message With Full Price And Markdown Price")
    public void shouldReturnPricesForPriceListMessageWithFullPriceAndMarkdownPrice() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithFullPriceAndMarkdown());
        expect(PriceListPriceFactory.buildPriceWithTprWithoutMergedPriceInfo());
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price For Price List Message With Full Price")
    public void shouldReturnPriceForPriceListMessageWithFullPrice() throws Exception {
        usingMessage(i0020MessageAssembly.assemblePriceListData());
        expect(PriceListPriceFactory.buildPriceWithoutMergedPriceInfo());
        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    @DisplayName("Should Return Price For Organisation Message With Multiple Currencies")
    public void shouldReturnPriceForOrganisationMessageWithMultipleCurrencies() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationDataWithMultipleCurrencies());
        expect(OrganisationPriceFactory.buildMulticurrencyPriceWithoutMergedPriceInfo());
        parseMessage();
        assertActualIsAsExpected();
    }
}
