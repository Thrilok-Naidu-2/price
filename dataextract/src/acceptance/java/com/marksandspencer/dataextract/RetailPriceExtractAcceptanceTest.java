package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.RetailPriceExtractConfig;
import com.marksandspencer.dataextract.configuration.RetailPriceExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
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

public class RetailPriceExtractAcceptanceTest extends AbstractPriceExtractAcceptanceTests {

    private static final String EXTRACT_NAME = RetailPriceExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retailpricelist?salesOrg=6000&priceList=21";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    protected static final String TEST_ID_BASE = "0000";

    protected static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private RetailPrice bpPrice;

    @Autowired
    @Qualifier("retailPriceBlobContextJson")
    private DataExtractBlobContext blobContextJson;

    @Autowired
    @Qualifier("retailPriceBlobContextZipped")
    private DataExtractBlobContext blobContextZipped;

    @Autowired
    private RetailPriceExtractProcessingConfig processingConfig;

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private GlnToPriceListCacheRepository glnToPriceListCacheRepository;

    @Autowired
    private CacheLoader cacheLoader;

    private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

    private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

    protected List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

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
        return blobContextJson;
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
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    @Override
    protected void clearUpTestFixure() {
        deleteTestPrices();
        ensureStatusEmpty();
    }

    @Override
    protected void buildTestFixture() {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, retailPrices);
        ensureStatusEmpty();
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(3));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(bpPrice);
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    @Override
    protected void assertContentValues(String blobContent) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
               mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(3));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(bpPrice);
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    private RetailPrice createTestRetailPrice(String id) {
        bpPrice = PriceFactory.createSalesOrgPriceListPrice(id, LocalDate.now().plusDays(2));
        retailPriceRepository.save(bpPrice);
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.save(glnToPriceListCache);
        cacheLoader.refresh();
        bpPrice = PriceFactory.createSalesOrgPriceListPrice(id, LocalDate.now().plusDays(2));
        return retailPriceRepository.save(bpPrice);
    }

    private void deleteTestPrices() {
        retailPriceRepository.deleteAll();
        glnToSapSiteCodeCacheRepository.delete(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.delete(glnToPriceListCache);
    }

    private void createTestPrices(int number, String idBase, Collection<RetailPrice> testRetailPrices) {
        for (int index = 0; index < number; index++) {
            RetailPrice testRetailPrice = createTestRetailPrice(idBase + (index + 1));
            testRetailPrices.add(testRetailPrice);
        }
    }

}