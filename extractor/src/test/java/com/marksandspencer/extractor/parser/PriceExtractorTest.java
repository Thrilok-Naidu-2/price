package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.I0165MessageAssembly;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.extractor.configuration.Constant.GBP;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;


public abstract class PriceExtractorTest {

	private static final String articleNo = "10010001";

	private static final String pricelist_Z200 = "1000";

	private static final String pricelist_Z205 = "05";

	private static final String fromDate = "2017-05-09";

	private static final String todate = "9999-12-31";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String CURRENCY_EURO = "EUR";

	private static final int UNIT_QUANTITY = 1;

	private static final String STORE_SITENO = "2148";

	@Mock
	private M032Service m032Service;

	@Mock
	private M031Service m031Service;

	@Mock
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	@InjectMocks
	private PriceExtractor priceExtractor;

	@InjectMocks
	private StorePriceExtractor storePriceExtractor;

	private I0020MessageAssembly i0020MessageAssembly;

	private I0165MessageAssembly i0165MessageAssembly;

	private PriceInfo fullPriceInfo;

	private PriceInfo fullPriceInfoWithMultipleCurrencies;

	private PriceInfo markdownPriceInfo;

	private PriceInfo markdownPriceInfoWithMultipleCurrencies;

	private List<String> messageTypes = new ArrayList<>();

	private Price expected;

	private I0020Message message;

	private List<Price> actual;

	private static final Price PRICE_KGM = PriceFactory.getPriceWithUom("KGM", true);

	private static final Price PRICE_EA = PriceFactory.getPriceWithUom("EA", true);

	private static final Price PRICE_INACTIVE_EA = PriceFactory.getPriceWithUom("EA", false);

	@Before
	public void setup() throws Exception {
		MockitoAnnotations.initMocks(this);
		when(m032Service.contains(anyString())).thenReturn(false);
		i0020MessageAssembly = new I0020MessageAssembly();
		i0165MessageAssembly = new I0165MessageAssembly();
		fullPriceInfo = createFullPriceInfoForAssertion();
		fullPriceInfoWithMultipleCurrencies = createFullPriceInfoWithMultipleCurrenciesForAssertion();
		markdownPriceInfo = createMarkDownPriceInfoForAssertion();
		markdownPriceInfoWithMultipleCurrencies = createMarkDownPriceInfoWithMultipleCurrenciesForAssertion();

		forMessageType(getMessageType());
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(messageTypes);
	}

	private void forMessageType(final String type) {
		messageTypes.add(type);
	}

	protected abstract String getMessageType();

	@Test
	public void shouldReturnFullPriceForMainChainSite() throws Exception {
		validateShouldReturnFullPriceForMainChainSite();
	}

	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPrice() throws Exception {
		validateShouldReturnPriceListWithFullPriceAndMarkDownPrice();
	}

	@Test
	public void shouldReturnFullPriceForOutletSite() throws Exception {
		validateShouldReturnFullPriceForOutletSite();
	}

	@Test
	public void shouldReturnStorePrice() throws Exception {
		validateShouldReturnStorePrice();
	}

	@Test
	public void shouldReturnFullPriceForMainChainWithMultipleCurrencies() throws Exception {
		validateShouldReturnFullPriceForMainChainWithMultipleCurrencies();
	}

	@Test
	public void shouldProcessKgmPrices() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices(messageTypes));
		forPriceList(pricelist_Z200);

		expect(PRICE_KGM);

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldProcessKgmPricesWhenBaseUomIsEaAndUnitTypeCodeIsForKgm() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesAndBaseUomIsEa(messageTypes));
		forPriceList(pricelist_Z200);

		expect(PRICE_INACTIVE_EA);

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldProcessEaPrices() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithEaPrices(messageTypes));
		forPriceList(pricelist_Z200);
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

	private void validateShouldReturnPriceListWithFullPriceAndMarkDownPrice() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForPriceMarkDown(messageTypes);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertPriceListResponseForPromotionalPrice(priceList);
	}

	private void validateShouldReturnFullPriceForOutletSite() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForOutlet(messageTypes);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z205);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForOutletSite(priceList);
	}

	private void validateShouldReturnFullPriceForMainChainSite() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChain(messageTypes);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainSite(priceList);
	}

	private void validateShouldReturnFullPriceForMainChainWithMultipleCurrencies() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChainWithMultipleCurrencies(messageTypes);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainWithMultipleCurrencies(priceList);
	}

	private  void validateShouldReturnStorePrice() throws Exception {
		final I0165Message i0165Message = i0165MessageAssembly.assembleData(messageTypes);
		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
		assertResponseForStorePrice(priceList);
	}

	private void assertResponseForMainChainSite(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);

	}

	private void assertResponseForMainChainWithMultipleCurrencies(final List<Price> priceList) {
		assertPriceResponseForMultipleCurrencies(priceList, pricelist_Z200);
	}

	private void assertResponseForOutletSite(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z205);
	}

	private void assertResponseForStorePrice(final List<Price> priceList) {
		assertPriceResponse(priceList, STORE_SITENO);
	}

	private void assertResponseForStorePriceWithMultipleCurrencies(final List<Price> priceList) {
		assertPriceResponseForMultipleCurrencies(priceList, STORE_SITENO);
	}

	private void assertPriceListResponseForPromotionalPrice(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);
	}

	private PriceInfo createFullPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		final List<PriceByCurrency> priceByCurrencyList = createFullPriceByCurrencyForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
		return priceInfo;
	}

	private PriceInfo createFullPriceInfoWithMultipleCurrenciesForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		final List<PriceByCurrency> priceByCurrencyList = createFullPriceWithMultipleCurrenciesForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		final List<PriceByCurrency> priceByCurrencyList = createMarkDownPriceByCurrencyForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		priceInfo.setConditionType(PriceEnums.ConditionType.TPR);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoWithMultipleCurrenciesForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		priceInfo.setConditionType(PriceEnums.ConditionType.TPR);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
		final List<PriceByCurrency> priceByCurrencyList = createMarkDownPriceWithMultipleCurrencesForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		return priceInfo;
	}

	private PriceInfo createPriceInfoForAssertion() {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setValidFrom(PriceValues.VALID_FROM);
		priceInfo.setValidTo(PriceValues.VALID_TO);
		return priceInfo;
	}

	private List<PriceByCurrency> createFullPriceByCurrencyForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(GBP);
		priceByCurrency.setUnitQty(UNIT_QUANTITY);
		priceByCurrency.setAmount(new BigDecimal(fullpriceAmount));
		priceByCurrencyList.add(priceByCurrency);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createFullPriceWithMultipleCurrenciesForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
		priceByCurrency1.setCurrency(PriceValues.CURRENCY);
		priceByCurrency1.setUnitQty(Integer.parseInt(PriceValues.QUANTITY));
		priceByCurrency1.setAmount(new BigDecimal(PriceValues.AMOUNT));
		priceByCurrencyList.add(priceByCurrency1);
//		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
//		priceByCurrency2.setCurrency(CURRENCY_EURO);
//		priceByCurrency2.setUnitQty(UNIT_QUANTITY);
//		priceByCurrency2.setAmount(new BigDecimal(fullpriceAmount));
//		priceByCurrencyList.add(priceByCurrency2);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createMarkDownPriceByCurrencyForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(PriceValues.CURRENCY);
		priceByCurrency.setUnitQty(Integer.parseInt(PriceValues.QUANTITY));
		priceByCurrency.setAmount(new BigDecimal(PriceValues.AMOUNT_MARKDOWN));
		priceByCurrencyList.add(priceByCurrency);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createMarkDownPriceWithMultipleCurrencesForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(GBP);
		priceByCurrency.setUnitQty(UNIT_QUANTITY);
		priceByCurrency.setAmount(new BigDecimal(markdownAmount));
		final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
		priceByCurrency1.setCurrency(CURRENCY_EURO);
		priceByCurrency1.setUnitQty(UNIT_QUANTITY);
		priceByCurrency1.setAmount(new BigDecimal(markdownAmount));
		priceByCurrencyList.add(priceByCurrency);
		priceByCurrencyList.add(priceByCurrency1);
		return priceByCurrencyList;
	}

	private void assertPriceResponse(final List<Price> priceList, String nodeId) {
		assertTrue(priceList.size() > 0);
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(PriceValues.ARTICLE_NUMBER));
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getNodeId(), is(nodeId));
			final List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceByUnitOfPriceList().get(0).getPriceInfoList();
			assertPriceInfoResponse(priceInfos);
		}
	}

	private void assertPriceResponseForMultipleCurrencies(final List<Price> priceList, String nodeId) {
		assertTrue(priceList.size() > 0);
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(PriceValues.ARTICLE_NUMBER));
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getNodeId(), is(nodeId));
			final List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceByUnitOfPriceList().get(0).getPriceInfoList();
			assertPriceInfoWithMultipleCurrenciesResponse(priceInfos);
		}
	}

	private void assertPriceInfoResponse(final List<PriceInfo> priceInfos) {
		assertTrue(priceInfos.size() > 0);
		for (PriceInfo priceInfo: priceInfos) {
			if (priceInfo.getConditionType() == PriceEnums.ConditionType.RETAIL) {
				assertThat(priceInfo, is(fullPriceInfo));
			} else if (priceInfo.getConditionType() == PriceEnums.ConditionType.TPR) {
				assertThat(priceInfo, is(markdownPriceInfo));
			}
		}
	}

	private void assertPriceInfoWithMultipleCurrenciesResponse(final List<PriceInfo> priceInfos) {
		assertTrue(priceInfos.size() > 0);
		for (PriceInfo priceInfo: priceInfos) {
			if (priceInfo.getConditionType() == PriceEnums.ConditionType.RETAIL) {
				assertThat(priceInfo, is(fullPriceInfoWithMultipleCurrencies));
			} else if (priceInfo.getConditionType() == PriceEnums.ConditionType.TPR) {
				assertThat(priceInfo, is(markdownPriceInfoWithMultipleCurrencies));
			}
		}
	}


}
