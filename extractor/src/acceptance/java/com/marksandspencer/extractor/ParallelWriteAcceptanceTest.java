package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.processor.PriceUpdateProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import scala.Int;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertEquals;

import static java.util.concurrent.Executors.newFixedThreadPool;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class ParallelWriteAcceptanceTest {

    private static final int PRICE_LISTS = 100;

    private static final int PRICE_LIST_DEFAULT = 10;

    private static final int RECORDS_PER_PRICE_LIST = 14;

    private static final String PRODUCT_ID = "123456";

    @Autowired
    private PriceRepositoryImpl priceRepositoryImpl;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private PriceUpdateProcessor priceUpdateProcessor;

    @After
    public void tearDown() {

    }

    @Test
    public void shouldSavePriceListsInParallel() throws InterruptedException {
        ExecutorService executor = newFixedThreadPool(5);

        for (int i = 0; i < PRICE_LISTS; i++) {
            final int j = i;
            final String priceList = (PRICE_LIST_DEFAULT + i) + "";
            executor.execute(() -> processRecordForPriceList(j, priceList));
        }

        Thread.sleep(5000);
        final List<Price> prices = priceRepository.findAll();
        final Price price = priceRepository.findByProductId(PRODUCT_ID);
        assertPriceHasNumberOfRecords(price, PRICE_LISTS);
    }

    @Test
    public void shouldUpdatePriceListsInParallel() throws InterruptedException {
        ExecutorService executor = newFixedThreadPool(5);

        for (int i = 0; i < PRICE_LISTS; i++) {
            final String priceList = (PRICE_LIST_DEFAULT + i) + "";
            executor.execute(() -> processRecordsForPriceList(priceList));
        }

        Thread.sleep(20000);
        final Price price = priceRepository.findByProductId(PRODUCT_ID);
        assertPriceHasNumberOfRecords(price, PRICE_LISTS * RECORDS_PER_PRICE_LIST);
    }

    private void processRecordsForPriceList(final String priceList) {
        for (int i = 0; i < RECORDS_PER_PRICE_LIST; i++) {
            final Price price = buildPrice(i, priceList);
            priceUpdateProcessor.processPrice(Arrays.asList(price), "1234", "I0020", "20");
        }
    }

    private void processRecordForPriceList(final int index, final String priceList) {
        final Price price = buildPrice(index, priceList);
        priceRepositoryImpl.updateHierarchy(price);
    }

    private Price buildPrice(final int index, final String priceList) {
        final Price price = new Price();
        price.setProductId(PRODUCT_ID);
        price.setCreatedTimeStamp(Instant.now());

        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLastUpdated(Instant.now());
        priceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
        priceHierarchy.setNodeId(priceList);

        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency("GBP");

        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(new BigDecimal(1.0));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setLastUpdated(Instant.now());
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setMessageId("12345");
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.now().plusDays(index * 2));
        priceInfo.setValidTo(LocalDate.now().plusDays((index * 2) + 1));

        priceByCurrency.setMergedPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setVka0PriceInfoList(Collections.emptyList());
        priceByCurrency.setVkp0PriceInfoList(Arrays.asList(priceInfo));

        priceByUnitOfPrice.setPriceByCurrency(Arrays.asList(priceByCurrency));

        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(priceByUnitOfPrice));

        price.setPriceHierarchies(Arrays.asList(priceHierarchy));

        return price;
    }

    private void assertPriceHasNumberOfRecords(final Price price, final int expectedNumberOfRecords) {
        int actualNumberOfRecords = 0;
        for (final PriceHierarchy priceHierarchy :  price.getPriceHierarchies()) {
            for (final PriceByUnitOfPrice priceByUnitOfPrice : priceHierarchy.getPriceByUnitOfPriceList()) {
                for (final PriceByCurrency priceByCurrency : priceByUnitOfPrice.getPriceByCurrency()) {
                    actualNumberOfRecords += priceByCurrency.getMergedPriceInfoList().size();
                }
            }
        }

        assertEquals(expectedNumberOfRecords, actualNumberOfRecords);
    }


}
