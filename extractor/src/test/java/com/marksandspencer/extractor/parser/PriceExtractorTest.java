package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.retail.I0020MessageAssembly;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;


public abstract class PriceExtractorTest {

	@Mock
	private M032Service m032Service;

	@Mock
	private M031Service m031Service;

	@Mock
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	@InjectMocks
	private PriceExtractor priceExtractor;

//	@InjectMocks
//	private StorePriceExtractor storePriceExtractor;

	private I0020MessageAssembly i0020MessageAssembly;

//	private I0165MessageAssembly i0165MessageAssembly;

	private List<String> messageTypes = new ArrayList<>();

	private Price expected;

	private I0020Message message;

	private List<Price> actual;

	private static final Price PRICE_FULL = PriceFactory.getPriceWithMainChainSite();

	private static final Price PRICE_FULL_AND_MARKDOWN = PriceFactory.getPriceWithFullAndMarkdown();

	private static final Price PRICE_OUTLET = PriceFactory.getOutletPrice();

	private static final Price PRICE_MULTIPLE_CURRENCIES = PriceFactory.getPriceWithMainChainAndMultipleCurrencies();

	private static final Price PRICE_KGM = PriceFactory.getPriceWithUom("KGM", true);

	private static final Price PRICE_EA = PriceFactory.getPriceWithUom("EA", true);

	private static final Price PRICE_INACTIVE_EA = PriceFactory.getPriceWithUom("EA", false);

	@Before
	public void setup() throws Exception {
		MockitoAnnotations.initMocks(this);
		setupM032Service();
		setupM031Service();
		i0020MessageAssembly = new I0020MessageAssembly();
//		i0165MessageAssembly = new I0165MessageAssembly();

		forMessageType(getMessageType());
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(messageTypes);
	}

	private void setupM032Service() throws Exception {
		when(m032Service.contains(PriceValues.NODE_ID_PRICE_LIST)).thenReturn(false);
		when(m032Service.contains(PriceValues.NODE_ID_ORGANISATION)).thenReturn(true);
	}

	private void setupM031Service() throws Exception {
		when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_PRICE_LIST)).thenReturn(PriceValues.NODE_ID_PRICE_LIST);
		when(m031Service.getPriceListFromSiteRef(PriceValues.SITE_REFERENCE_ORGANISATION)).thenReturn(PriceValues.NODE_ID_ORGANISATION);
	}

	private void forMessageType(final String type) {
		messageTypes.add(type);
	}

	protected abstract String getMessageType();

	@Test
	public void shouldReturnFullPriceForMainChainSite() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForMainChain(messageTypes));

		expect(PRICE_FULL);

		parseMessage();

		assertActualIsAsExpected();

	}

	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPrice() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForPriceMarkDown(messageTypes));

		expect(PRICE_FULL_AND_MARKDOWN);

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnFullPriceForOutletSite() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForOutlet(messageTypes));

		expect(PRICE_OUTLET);

		parseMessage();
		assertActualIsAsExpected();
	}

/*	@Test
	public void shouldReturnStorePrice() throws Exception {
		validateShouldReturnStorePrice();
	}*/

	@Test
	public void shouldReturnFullPriceForMainChainWithMultipleCurrencies() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForMainChainWithMultipleCurrencies(messageTypes));

		expect(PRICE_MULTIPLE_CURRENCIES);

		parseMessage();
		assertActualIsAsExpected();
	}

	@Test
	public void shouldProcessKgmPrices() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices(messageTypes));

		expect(PRICE_KGM);

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldProcessKgmPricesWhenBaseUomIsEaAndUnitTypeCodeIsForKgm() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesAndBaseUomIsEa(messageTypes));

		expect(PRICE_INACTIVE_EA);

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldProcessEaPrices() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithEaPrices(messageTypes));

		expect(PRICE_EA);

		parseMessage();

		assertActualIsAsExpected();
	}

	private void usingMessage(final I0020Message message) {
		this.message = message;
	}

	private void forPriceList(final String priceList) throws Exception {
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(priceList);
	}

	private void expect(final Price expected) {
		this.expected = expected;
	}

	private void parseMessage() {
		actual = priceExtractor.parse(message);
	}

	private void assertActualIsAsExpected() {
		assertThat(actual.size(), is(1));
		assertThat(actual.get(0), is(expected));
	}

//	private  void validateShouldReturnStorePrice() throws Exception {
//		final I0165Message i0165Message = i0165MessageAssembly.assembleData(messageTypes);
//		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
//		assertResponseForStorePrice(priceList);
//	}

//	private void assertResponseForStorePrice(final List<Price> priceList) {
//		assertPriceResponse(priceList, STORE_SITENO);
//	}

}
