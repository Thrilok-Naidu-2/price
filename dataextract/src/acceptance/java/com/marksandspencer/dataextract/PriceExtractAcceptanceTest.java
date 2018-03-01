package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.PriceConfig;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.dataextract.repository.PriceRepository;
import com.marksandspencer.dataextract.testdata.CacheLoaderFactory;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import com.marksandspencer.utils.middleware.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import com.mongodb.*;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import io.restassured.parsing.Parser;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.net.URI;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import static java.util.Arrays.asList;

public class PriceExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = "Retail";

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retailpricelist?salesOrg=6000&priceList=21";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    private static final String BP_SALES_ORG = "6000";

    private static final String BP_PRICE_LIST = "21";

    private static final String BP_PRODUCT_ID = "123456789";

    private static final String DEFAULT_PRODUCT_ID = "987654321";

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private GlnToPriceListCacheRepository glnToPriceListCacheRepository;

    @Autowired
    private CacheLoader cacheLoader;

    private List<GlnToPriceListCache> glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();

    private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();

    @Value("${storage.blob.resourceContext.priceExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.priceExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.priceExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.priceExtract.blobName}")
    private String blobName;

    private Price bpPrice;

    private RetailPrice defaultPrice;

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
        bpPrice = PriceFactory.createSalesOrgPriceListPrice(BP_PRODUCT_ID, LocalDate.now().plusDays(2), BP_SALES_ORG, BP_PRICE_LIST);
       // priceRepository.save(bpPrice);
      //  defaultPrice = PriceFactory.createDefaultRetailPrice(DEFAULT_PRODUCT_ID, LocalDate.now().plusDays(2));
       // priceRepository.save(defa

      //  List<Price> prices = new ArrayList<>();

       // try {
       // MongoTemplate mongoTemplate = mongoTemplate();
        //mongoTemplate.getDb();
         //   mongoTemplate().createCollection("Price");
          //  mongoTemplate().save(bpPrice, "Price");
            //prices =  mongoTemplate().findAll(Price.class);
           // DBCollection dbCollection = mongoTemplate.getCollection("Price");
         //   DBObject ping = new BasicDBObject("ping", "1");
         //   mongoTemplate.getDb().getMongo().getDB("regDB").command(ping);
        //} catch (Exception e) {
         //   System.out.print("in");
       // }

        priceRepository.save(bpPrice);
       // price.save();

        //List<Price> retailPrice = priceRepository.findAll();

         /**
        List<RetailPrice> prices = new ArrayList<>();

        List<String> stores =  new ArrayList<>();
        stores.add("5526");
        stores.add("0078");

        try {

             prices = priceRepository.findRetailPriceBySalesOrgAndPriceListForDate(BP_SALES_ORG, BP_PRICE_LIST, getYesterday(), null);

        } catch (Throwable throwable)  {

        } **/
        System.out.println("saved prices to repo");
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.save(glnToPriceListCache);
        cacheLoader.refresh();
    }

    @Override
    protected void deleteTestEntities() {
    //    priceRepository.delete(bpPrice.getProductId());
      //  priceRepository.delete(defaultPrice.getProductId());
        glnToSapSiteCodeCacheRepository.delete(glnToSapSiteCodeCache);
        glnToPriceListCacheRepository.delete(glnToPriceListCache);
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        RetailPrice[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(RetailPrice[].class);

        assertThat(prices.length, equalTo(1));
        assertTrue((asList(prices).contains(bpPrice)));
    }

    private Date getYesterday() throws ParseException {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -1);
        SimpleDateFormat sdf = new SimpleDateFormat(("yyyy-MM-dd"));
        Date yesterdayWithoutTime = sdf.parse(sdf.format(c.getTime()));
        return yesterdayWithoutTime;
    }

    public Mongo mongo() throws Exception {
        return new MongoClient("localhost", 27017);
    }

    public MongoTemplate mongoTemplate() throws Exception {
        return new MongoTemplate(mongo(), "regDB");
    }
}