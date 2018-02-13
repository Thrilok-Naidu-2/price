package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.I0020MessageAssembly;
import com.marksandspencer.extractor.factory.I0165MessageAssembly;
import com.marksandspencer.utils.middleware.service.M031Service;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.assertThat;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;
import static org.mockito.Matchers.anyString;


public class PriceExtractorTest {

	private static final String articleNo = "10010001";

	private static final String pricelist_Z200 = "1000";

	private static final String pricelist_Z205 = "05";

	private static final String mainchain = "MAINCHAIN";

	private static final String outlet = "OUTLET";

	private static final String baseUom = "EA";

	private static final String RETAIL = "RETAIL";

	private static final String TEMPORARY_PRICE_REDUCTION = "TPR";

	private static final String fromDate = "2017-05-09";

	private static final String todate = "9999-12-31";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	private static final String CURRENCY_EURO = "EUR";

	private static final int UNIT_QUANTITY = 1;

	private static final String STORE_SITENO = "0000002148";


	@Mock
	private M031Service m031Service;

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

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		i0020MessageAssembly = new I0020MessageAssembly();
		i0165MessageAssembly = new I0165MessageAssembly();
		fullPriceInfo = createFullPriceInfoForAssertion();
		fullPriceInfoWithMultipleCurrencies = createFullPriceInfoWithMultipleCurrenciesForAssertion();
		markdownPriceInfo = createMarkDownPriceInfoForAssertion();
		markdownPriceInfoWithMultipleCurrencies = createMarkDownPriceInfoWithMultipleCurrenciesForAssertion();
	}

	@Test
	public void shouldReturnFullPriceForMainChainSite() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChain();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainSite(priceList);
	}


	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPrice() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForPriceMarkDown();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertPriceListResponseForPromotionalPrice(priceList);
	}

	@Test
	public void shouldReturnFullPriceForMainChainWithMultipleCurrencies() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChainWithMultipleCurrencies();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainWithMultipleCurrencies(priceList);
	}

	@Test
	public void shouldReturnFullPriceForOutletSite() throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForOutlet();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z205);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForOutletSite(priceList);
	}

	@Test
	public void shouldReturnStorePrice() {
		final I0165Message i0165Message = i0165MessageAssembly.assembleData();
		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
		assertResponseForStorePrice(priceList);
	}

	@Test
	public void shouldReturnStorePriceForMultipleCurrencies() {
		final I0165Message i0165Message = i0165MessageAssembly.assembleDataForMultipleCurrencies();
		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
		assertResponseForStorePriceWithMultipleCurrencies(priceList);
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
		priceInfo.setPriceTypeCondition(RETAIL);
		return priceInfo;
	}

	private PriceInfo createFullPriceInfoWithMultipleCurrenciesForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		final List<PriceByCurrency> priceByCurrencyList = createFullPriceWithMultipleCurrenciesForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		priceInfo.setPriceTypeCondition(RETAIL);
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		final List<PriceByCurrency> priceByCurrencyList = createMarkDownPriceByCurrencyForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		priceInfo.setPriceTypeCondition(TEMPORARY_PRICE_REDUCTION);
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoWithMultipleCurrenciesForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		priceInfo.setPriceTypeCondition(TEMPORARY_PRICE_REDUCTION);
		final List<PriceByCurrency> priceByCurrencyList = createMarkDownPriceWithMultipleCurrencesForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
		return priceInfo;
	}

	private PriceInfo createPriceInfoForAssertion() {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setValidFrom(LocalDate.parse(fromDate));
		priceInfo.setValidTo(LocalDate.parse(todate));
		priceInfo.setUnitOfPrice(baseUom);
		return priceInfo;
	}

	private List<PriceByCurrency> createFullPriceByCurrencyForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currencyKey);
		priceByCurrency.setUnitQty(UNIT_QUANTITY);
		priceByCurrency.setAmount(new BigDecimal(fullpriceAmount));
		priceByCurrencyList.add(priceByCurrency);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createFullPriceWithMultipleCurrenciesForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
		priceByCurrency1.setCurrency(currencyKey);
		priceByCurrency1.setUnitQty(UNIT_QUANTITY);
		priceByCurrency1.setAmount(new BigDecimal(fullpriceAmount));
		priceByCurrencyList.add(priceByCurrency1);
		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
		priceByCurrency2.setCurrency(CURRENCY_EURO);
		priceByCurrency2.setUnitQty(UNIT_QUANTITY);
		priceByCurrency2.setAmount(new BigDecimal(fullpriceAmount));
		priceByCurrencyList.add(priceByCurrency2);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createMarkDownPriceByCurrencyForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currencyKey);
		priceByCurrency.setUnitQty(UNIT_QUANTITY);
		priceByCurrency.setAmount(new BigDecimal(markdownAmount));
		priceByCurrencyList.add(priceByCurrency);
		return priceByCurrencyList;
	}

	private List<PriceByCurrency> createMarkDownPriceWithMultipleCurrencesForAssertion() {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(currencyKey);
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
			assertThat(price.getProductId(), is(articleNo));
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getNodeId(), is(nodeId));
			final List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceInfoList();
			assertPriceInfoResponse(priceInfos);
		}
	}

	private void assertPriceResponseForMultipleCurrencies(final List<Price> priceList, String nodeId) {
		assertTrue(priceList.size() > 0);
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(articleNo));
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getNodeId(), is(nodeId));
			final List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceInfoList();
			assertPriceInfoWithMultipleCurrenciesResponse(priceInfos);
		}
	}

	private void assertPriceInfoResponse(final List<PriceInfo> priceInfos) {
		assertTrue(priceInfos.size() > 0);
		for (PriceInfo priceInfo: priceInfos) {
			if (priceInfo.getPriceTypeCondition().equalsIgnoreCase(RETAIL)) {
				assertThat(priceInfo, is(fullPriceInfo));
			} else if (priceInfo.getPriceTypeCondition().equalsIgnoreCase(TEMPORARY_PRICE_REDUCTION)) {
				assertThat(priceInfo, is(markdownPriceInfo));
			}
		}
	}

	private void assertPriceInfoWithMultipleCurrenciesResponse(final List<PriceInfo> priceInfos) {
		assertTrue(priceInfos.size() > 0);
		for (PriceInfo priceInfo: priceInfos) {
			if (priceInfo.getPriceTypeCondition().equalsIgnoreCase(RETAIL)) {
				assertThat(priceInfo, is(fullPriceInfoWithMultipleCurrencies));
			} else if (priceInfo.getPriceTypeCondition().equalsIgnoreCase(TEMPORARY_PRICE_REDUCTION)) {
				assertThat(priceInfo, is(markdownPriceInfoWithMultipleCurrencies));
			}
		}
	}


}
