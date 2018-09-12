package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.WholesalePriceExtractConfig;
import com.marksandspencer.dataextract.configuration.WholesalePriceExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class  WholesalePriceExtractAcceptanceTest extends AbstractPriceExtractAcceptanceTests {

	private static final String EXTRACT_NAME = WholesalePriceExtractConfig.EXTRACT_STATUS_RECORD_NAME;

	private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesalepricelist?salesOrg=6000&priceList=21";

	private static final int NUM_OF_WHOLESALE_PRICES = 3;

	protected static final String TEST_ID_BASE = "0000";

	protected static final String WHOLESALE_ID_BASE = TEST_ID_BASE + "1";

	protected List<WholesalePrice> wholesalePrices = new ArrayList<>(NUM_OF_WHOLESALE_PRICES);

	private WholesalePrice bpPrice;

	@Autowired
	private WholesalePriceRepository wholesalePriceRepository;

	@Autowired
	private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

	@Autowired
	private GlnToPriceListCacheRepository glnToPriceListCacheRepository;

	@Autowired
	private CacheLoader cacheLoader;

	private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

	private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

	@Autowired
	@Qualifier("wholesalePriceBlobContextJson")
	private DataExtractBlobContext blobContext;

	@Autowired
	@Qualifier("wholesalePriceBlobContextZipped")
	private DataExtractBlobContext blobContextZipped;

	@Autowired
	private WholesalePriceExtractProcessingConfig processingConfig;

	@Override
	protected String getExtractName() {
		return EXTRACT_NAME;
	}

	@Override
	protected String getRequestPath() {
		return DATA_EXTRACT_PATH;
	}

	@Override
	protected DataExtractBlobContext getBlobContextJson() {
		return blobContext;
	}

	@Override
	protected DataExtractBlobContext getZippedBlobContext() {
		return blobContextZipped;
	}

	@Override
	protected ProcessingConfig getProcessingConfig() {
		return processingConfig;
	}

	@Override
	protected void assertEmptyCollection() {
		long numOfWholesalePricesBeforeTest = wholesalePriceRepository.count();
		assertThat(USAGE_MESSAGE, numOfWholesalePricesBeforeTest, is(0L));
	}

	@Override
	protected void clearUpTestFixure() {
		deleteTestPrices();
		ensureStatusEmpty();
	}

	@Override
	protected void buildTestFixture() {
		createTestPrices(NUM_OF_WHOLESALE_PRICES, WHOLESALE_ID_BASE, wholesalePrices);
		ensureStatusEmpty();
	}

	@Override
	protected void assertContentValues(ValidatableResponse blobContent) {
		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[] prices =
				blobContent
						.defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
						.extract().as(com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

		assertThat(prices.length, equalTo(3));
		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(bpPrice);

		assertTrue((asList(prices).contains(mappedPrice)));
	}

	@Override
	protected void assertContentValues(String blobContent) throws IOException {
		ObjectMapper mapper = new ObjectMapper();

		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[] prices =
				mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

		assertThat(prices.length, equalTo(3));
		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(bpPrice);

		assertTrue((asList(prices).contains(mappedPrice)));
	}

	private WholesalePrice createTestWholesalePrice(String id) {
		bpPrice = PriceFactory.createDefaultWholesalePrice(id, LocalDate.now().plusDays(2));
		wholesalePriceRepository.save(bpPrice);
		glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
		glnToPriceListCacheRepository.save(glnToPriceListCache);
		cacheLoader.refresh();
		bpPrice = PriceFactory.createDefaultWholesalePrice(id, LocalDate.now().plusDays(2));
		return wholesalePriceRepository.save(bpPrice);
	}

	private void deleteTestPrices() {
		wholesalePriceRepository.deleteAll();
		glnToSapSiteCodeCacheRepository.delete(glnToSapSiteCodeCache);
		glnToPriceListCacheRepository.delete(glnToPriceListCache);
	}

	private void createTestPrices(int number, String idBase, Collection<WholesalePrice> testWholesalePrices) {
		for (int index = 0; index < number; index++) {
			WholesalePrice testWholesalePrice = createTestWholesalePrice(idBase + (index + 1));
			testWholesalePrices.add(testWholesalePrice);
		}
	}
}
