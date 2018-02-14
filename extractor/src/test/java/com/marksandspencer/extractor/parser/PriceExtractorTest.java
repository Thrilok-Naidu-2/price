package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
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

import static com.marksandspencer.extractor.configuration.Constant.DIRC;
import static com.marksandspencer.extractor.configuration.Constant.MODI;
import static com.marksandspencer.extractor.configuration.Constant.EA;
import static com.marksandspencer.extractor.configuration.Constant.RETAIL;
import static com.marksandspencer.extractor.configuration.Constant.GBP;

import static org.junit.Assert.assertThat;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Matchers.anyString;

public class PriceExtractorTest {

	private static final String articleNo = "10010001";

	private static final String pricelist_Z200 = "1000";

	private static final String pricelist_Z205 = "05";

	private static final String TEMPORARY_PRICE_REDUCTION = "TPR";

	private static final String fromDate = "2017-05-09";

	private static final String todate = "9999-12-31";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final int UNIT_QUANTITY = 1;

	private static final String STORE_SITENO = "0000002148";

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

	private PriceInfo markdownPriceInfo;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		i0020MessageAssembly = new I0020MessageAssembly();
		i0165MessageAssembly = new I0165MessageAssembly();
		fullPriceInfo = createFullPriceInfoForAssertion();
		markdownPriceInfo = createMarkDownPriceInfoForAssertion();
	}

	@Test
	public void shouldReturnFullPriceForMainChainSiteModi() throws Exception {
		validateShouldReturnFullPriceForMainChainSite(MODI);
	}

	@Test
	public void shouldReturnFullPriceForMainChainSiteDirc() throws Exception {
		validateShouldReturnFullPriceForMainChainSite(DIRC);
	}

	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPriceModi() throws Exception {
		validateShouldReturnPriceListWithFullPriceAndMarkDownPrice(MODI);
	}

	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPriceDirc() throws Exception {
		validateShouldReturnPriceListWithFullPriceAndMarkDownPrice(DIRC);
	}

	@Test
	public void shouldReturnFullPriceForOutletSiteModi() throws Exception {
		validateShouldReturnFullPriceForOutletSite(MODI);
	}

	@Test
	public void shouldReturnFullPriceForOutletSiteDirc() throws Exception {
		validateShouldReturnFullPriceForOutletSite(DIRC);
	}

	@Test
	public void shouldReturnStorePrice() {
		final I0165Message i0165Message = i0165MessageAssembly.assembleData();
		final List<Price> priceList = storePriceExtractor.parse(i0165Message);
		assertResponseForStorePrice(priceList);
	}

	private void validateShouldReturnFullPriceForMainChainSite(final String assortmentListChangeIndicator) throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChain(assortmentListChangeIndicator);
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListChangeIndicator);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainSite(priceList);
	}

	private void validateShouldReturnPriceListWithFullPriceAndMarkDownPrice(final String assortmentListChangeIndicator) throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForPriceMarkDown(assortmentListChangeIndicator);
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListChangeIndicator);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z200);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertPriceListResponseForPromotionalPrice(priceList);
	}

	private void validateShouldReturnFullPriceForOutletSite(final String assortmentListChangeIndicator) throws Exception {
		final I0020Message i0020Message = i0020MessageAssembly.assembleDataForOutlet(assortmentListChangeIndicator);
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListChangeIndicator);
		when(m031Service.getPriceListFromSiteRef(anyString())).thenReturn(pricelist_Z205);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForOutletSite(priceList);
	}

	private void assertResponseForMainChainSite(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);

	}

	private void assertResponseForOutletSite(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z205);
	}

	private void assertResponseForStorePrice(final List<Price> priceList) {
		assertPriceResponse(priceList, STORE_SITENO);
	}

	private void assertPriceListResponseForPromotionalPrice(final List<Price> priceList) {
		assertPriceResponse(priceList, pricelist_Z200);
	}

	private PriceInfo createFullPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		priceInfo.setPriceTypeCondition(RETAIL);
		priceInfo.setAmount(new BigDecimal(fullpriceAmount));
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoForAssertion() {
		final PriceInfo priceInfo = createPriceInfoForAssertion();
		priceInfo.setPriceTypeCondition(TEMPORARY_PRICE_REDUCTION);
		priceInfo.setAmount(new BigDecimal(markdownAmount));
		return priceInfo;
	}

	private PriceInfo createPriceInfoForAssertion() {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setValidFrom(LocalDate.parse(fromDate));
		priceInfo.setValidTo(LocalDate.parse(todate));
		priceInfo.setCurrency(GBP);
		priceInfo.setUnitOfPrice(EA);
		priceInfo.setUnitQty(UNIT_QUANTITY);
		return priceInfo;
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
}
