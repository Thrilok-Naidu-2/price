package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.PriceConfig;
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
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class WholesalePriceExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = "Wholesale";

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesalepricelist?salesOrg=6000&priceList=21";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    private static final String BP_PRODUCT_ID = "123456789";

    @Autowired
    private PriceConfig priceConfig;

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

    @Value("${storage.blob.resourceContext.wholesalePriceExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.wholesalePriceExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.wholesalePriceExtract.blobName}")
    private String blobName;

    @Value("${storage.blob.resourceContext.wholesalePriceExtract.blobNameZipped}")
    private String blobNameZipped;

    private WholesalePrice bpPrice;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected URI getBaseUrl() {
        return priceConfig.getEndpoint();
    }

    @Override
    protected String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + containerName + "/" + blobName;
    }

    @Override
    protected String getZippedResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + containerName + "/" + blobNameZipped;
    }

    @Override
    protected String getExtractContentSchemaJson() {
        return EXTRACT_CONTENT_SCHEMA_JSON;
    }

    @Override
    protected int getExtractInterval() {
        return extractInterval;
    }

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    @Override
    protected void createTestEntities() {
        bpPrice = PriceFactory.createDefaultWholesalePrice(BP_PRODUCT_ID, LocalDate.now().plusDays(2));
        wholesalePriceRepository.save(bpPrice);
        System.out.println("saved prices to repo");
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.save(glnToPriceListCache);
        cacheLoader.refresh();
    }

    @Override
    protected void deleteTestEntities() {
        wholesalePriceRepository.delete(bpPrice.getProductId());
        glnToSapSiteCodeCacheRepository.delete(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.delete(glnToPriceListCache);
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as( com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

        assertThat(prices.length, equalTo(1));
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(bpPrice);

        assertTrue((asList(prices).contains(mappedPrice)));
    }

    @Override
    protected void assertContentValues(String blobContent) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

        assertThat(prices.length, equalTo(1));
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(bpPrice);

        assertTrue((asList(prices).contains(mappedPrice)));
    }
}
