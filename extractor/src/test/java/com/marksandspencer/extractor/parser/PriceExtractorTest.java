package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.I0020MessageAssembly;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertThat;
import static org.hamcrest.CoreMatchers.is;


public class PriceExtractorTest {

	private static final String articleNo = "10010001";

	private static final String mainchain_siteNo = "Z200";

	private static final String mainchain = "MAINCHAIN";

	private static final String outlet = "OUTLET";

	private static final String baseUom = "EA";

	private static final String fullPrice = "F";

	private static final String markdownPrice = "M";

	private static final String fromDate = "2017-05-09";

	private static final String todate = "9999-12-31";

	private static final String fullpriceAmount = "33.00";

	private static final String markdownAmount = "13.00";

	private static final String currencyKey = "GBP";

	@InjectMocks
	private PriceExtractor priceExtractor;

	private I0020MessageAssembly i0020MessageAssembly;

	private PriceInfo fullPriceInfo;

	private PriceInfo markdownPriceInfo;


	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		i0020MessageAssembly = new I0020MessageAssembly();
		fullPriceInfo = createFullPriceInfoForAssertion();
		markdownPriceInfo = createMarkDownPriceInfoForAssertion();
	}

	@Test
	public void shouldReturnFullPriceForMainChainSite() {
		I0020Message i0020Message = i0020MessageAssembly.assembleDataForMainChain();
		List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForMainChainSite(priceList);
	}


	@Test
	public void shouldReturnPriceListWithFullPriceAndMarkDownPrice() {
		I0020Message i0020Message = i0020MessageAssembly.assembleDataForPriceMarkDown();
		List<Price> priceList = priceExtractor.parse(i0020Message);
		assertPriceListResponseForPromotionalPrice(priceList);
	}

	@Test
	public void shouldReturnFullPriceForOutletSite() {
		I0020Message i0020Message = i0020MessageAssembly.assembleDataForOutlet();
		List<Price> priceList = priceExtractor.parse(i0020Message);
		assertResponseForOutletSite(priceList);
	}

	private void assertResponseForMainChainSite(List<Price> priceList) {
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(articleNo));
			List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getHierarchyType(),is(mainchain));
			List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceInfoList();
			assertPriceInfoResponse(priceInfos.get(0),fullPriceInfo);
		}
	}

	private void assertPriceListResponseForPromotionalPrice(List<Price> priceList) {
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(articleNo));
			List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getHierarchyType(),is(mainchain));
			List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceInfoList();
			for (PriceInfo priceInfo: priceInfos) {
				if (priceInfo.getPriceTypeIndicator().equalsIgnoreCase(fullPrice)) {
					assertPriceInfoResponse(priceInfo,fullPriceInfo);
				}
				else if (priceInfo.getPriceTypeIndicator().equalsIgnoreCase(markdownPrice)) {
					assertPriceInfoResponse(priceInfo,markdownPriceInfo);
				}
			}
		}
	}

	private void assertResponseForOutletSite(List<Price> priceList) {
		for (Price price: priceList) {
			assertThat(price.getProductId(), is(articleNo));
			List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies();
			assertThat(priceHierarchies.get(0).getHierarchyType(),is(outlet));
			List<PriceInfo> priceInfos = priceHierarchies.get(0).getPriceInfoList();
			assertPriceInfoResponse(priceInfos.get(0),fullPriceInfo);
		}
	}

	private void assertPriceInfoResponse(PriceInfo actualPriceInfo,PriceInfo expectedPriceInfo) {
		assertThat(actualPriceInfo.getPriceTypeIndicator(),is(expectedPriceInfo.getPriceTypeIndicator()));
		assertThat(actualPriceInfo.getAmount(),is(expectedPriceInfo.getAmount()));
		assertThat(actualPriceInfo.getValidFrom(),is(expectedPriceInfo.getValidFrom()));
		assertThat(actualPriceInfo.getValidTo(),is(expectedPriceInfo.getValidTo()));
		assertThat(actualPriceInfo.getCurrency(),is(expectedPriceInfo.getCurrency()));
	}

	private PriceInfo createFullPriceInfoForAssertion() {
		PriceInfo priceInfo = new PriceInfo();
		priceInfo.setPriceTypeIndicator(fullPrice);
		priceInfo.setAmount(new BigDecimal(fullpriceAmount));
		priceInfo.setValidFrom(LocalDate.parse(fromDate));
		priceInfo.setValidTo(LocalDate.parse(todate));
		priceInfo.setCurrency(currencyKey);
		return priceInfo;
	}

	private PriceInfo createMarkDownPriceInfoForAssertion() {
		PriceInfo priceInfo = new PriceInfo();
		priceInfo.setPriceTypeIndicator(markdownPrice);
		priceInfo.setAmount(new BigDecimal(markdownAmount));
		priceInfo.setValidFrom(LocalDate.parse(fromDate));
		priceInfo.setValidTo(LocalDate.parse(todate));
		priceInfo.setCurrency(currencyKey);
		return priceInfo;
	}
}
