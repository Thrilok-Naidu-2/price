package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.I0036MessageAssembly;
import com.marksandspencer.utils.middleware.service.M031Service;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;


public class PriceExtractorTest {

	private static final String articleNo = "10010001";

	private static final String pricelist_Z200 = "1000";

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


	@Mock
	private M031Service m031Service;

	@InjectMocks
	private WholesalePriceExtractor wholesalePriceExtractor;

	private I0036MessageAssembly i0036MessageAssembly;

	private PriceInfo fullPriceInfo;

	private PriceInfo fullPriceInfoWithMultipleCurrencies;

	private PriceInfo markdownPriceInfo;

	private PriceInfo markdownPriceInfoWithMultipleCurrencies;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		i0036MessageAssembly = new I0036MessageAssembly();
		fullPriceInfo = createFullPriceInfoForAssertion();
		fullPriceInfoWithMultipleCurrencies = createFullPriceInfoWithMultipleCurrenciesForAssertion();
		markdownPriceInfo = createMarkDownPriceInfoForAssertion();
		markdownPriceInfoWithMultipleCurrencies = createMarkDownPriceInfoWithMultipleCurrenciesForAssertion();
	}

	@Test
	public void shouldReturnWholesalePrice() throws Exception {
		final I0036Message i0036Message = i0036MessageAssembly.assembleData();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = wholesalePriceExtractor.parse(i0036Message);
		assertResponseForWholesalePrice(priceList);
	}

	@Test
	public void shouldReturnFullPriceWithMultipleCurrencies() throws Exception {
		final I0036Message i0020Message = i0036MessageAssembly.assembleDataWithMultipleCurrencies();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = wholesalePriceExtractor.parse(i0020Message);
		assertResponseForWholesalePriceWithMultipleCurrencies(priceList);
	}

	@Test
	public void shouldReturnPriceListWithWholesalePriceAndMarkDownPrice() throws Exception {
		final I0036Message i0036Message = i0036MessageAssembly.assembleDataForPriceMarkDown();
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = wholesalePriceExtractor.parse(i0036Message);
		assertPriceListResponseForPromotionalPrice(priceList);
	}

	private void assertResponseForWholesalePrice(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);
	}

	private void assertResponseForWholesalePriceWithMultipleCurrencies(final List<Price> priceList) {
		assertPriceResponseForMultipleCurrencies(priceList, pricelist_Z200);

	}

	private void assertPriceListResponseForPromotionalPrice(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);
	}

	private PriceInfo createFullPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		priceInfo.setPriceTypeCondition(RETAIL);
		final List<PriceByCurrency> priceByCurrencyList = createFullPriceByCurrencyForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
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
		priceInfo.setPriceTypeCondition(TEMPORARY_PRICE_REDUCTION);
		final List<PriceByCurrency> priceByCurrencyList = createMarkDownPriceByCurrencyForAssertion();
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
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
