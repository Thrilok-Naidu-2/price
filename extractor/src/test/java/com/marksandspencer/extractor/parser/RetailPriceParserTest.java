package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import com.marksandspencer.extractor.processor.FilteredPriceEventUpdateProcessor;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@MockitoSettings(strictness = Strictness.LENIENT) //TODO Refactor the tests so as to remove the 'LINIENT' strictness
public class RetailPriceParserTest extends AbstractRetailPriceParserTest {

    private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    @Mock
    private FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor;

    @Test
    public void shouldReturnPriceForOrganisationMessage() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationData());

        expect(OrganisationPriceFactory.buildPriceWithoutMergedPriceInfo());

        parseMessage();

        assertActualIsAsExpected();
    }

    @Test
    public void shouldNotSaveFilteredPriceWhenNoFilters() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationData());

        expect(OrganisationPriceFactory.buildPriceWithoutMergedPriceInfo());

        parseMessage();

        verify(filteredPriceEventUpdateProcessor, times(0)).saveFilteredPriceEventsData(any());

        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPricesForPriceListMessageWithFullPriceAndMarkdownPrice() throws Exception {
        usingMessage(i0020MessageAssembly.assembleDataWithFullPriceAndMarkdown());

        expect(PriceListPriceFactory.buildPriceWithTprWithoutMergedPriceInfo());

        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceForPriceListMessageWithFullPrice() throws Exception {
        usingMessage(i0020MessageAssembly.assemblePriceListData());

        expect(PriceListPriceFactory.buildPriceWithoutMergedPriceInfo());

        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnPriceForOrganisationMessageWithMultipleCurrencies() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationDataWithMultipleCurrencies());

        expect(OrganisationPriceFactory.buildMulticurrencyPriceWithoutMergedPriceInfo());

        parseMessage();
        assertActualIsAsExpected();
    }

    @Test
    public void shouldReturnAssortmentTypeList() throws Exception {
        usingMessage(i0020MessageAssembly.assembleOrganisationData());
        parseMessage();
        assertEquals(PriceEnums.AssortmentListType.ClothingAndHome, actual.get(0).getAssortmentListType());
    }

    @Test
    public void shouldReturnDeactivatedTpr() throws Exception {
        usingMessage(i0020MessageAssembly.assemblePriceListDataWithDeactivatedTpr());
        expect(PriceListPriceFactory.buildPriceWithTDeactivatedTpr());
        parseMessage();
        assertActualIsAsExpected();
    }

}
