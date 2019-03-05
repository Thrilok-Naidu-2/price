package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.processor.PriceUpdateProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class ParallelWriteAcceptanceTest {

    private static final int PRICE_LISTS = 100;

    private static final int PRICE_LIST_DEFAULT = 10;

    private static final String PRODUCT_ID = PriceValues.ARTICLE_NUMBER;

    private static final String MESSAGE_ID = PriceValues.MESSAGE_ID;

    private static final String IDOC_NUMBER = PriceValues.IDOC_NUMBER;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private PriceUpdateProcessor priceUpdateProcessor;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");

        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);

    }

    @After
    public void tearDown() {
        priceRepository.deleteById(PRODUCT_ID);
    }

    @Test
    public void shouldSavePriceListsInParallel() throws InterruptedException {
        final int recordsPerPriceList = 1;
        savePriceListsInParallel(recordsPerPriceList);
        final Price price = priceRepository.findByProductId(PRODUCT_ID);
        assertPriceHasNumberOfRecords(price, PRICE_LISTS * recordsPerPriceList);
    }

    @Test
    public void shouldUpdatePriceListsInParallel() throws InterruptedException {
        final int recordsPerPriceList = 1;
        savePriceListsInParallel(recordsPerPriceList);
        final Price price = priceRepository.findByProductId(PRODUCT_ID);
        assertPriceHasNumberOfRecords(price, PRICE_LISTS * recordsPerPriceList);
    }

    private void savePriceListsInParallel(final int recordsPerPriceList) throws InterruptedException {
        final ExecutorService executor =  newFixedThreadPool(PRICE_LISTS);
        CountDownLatch latch = new CountDownLatch(PRICE_LISTS);
        for (int i = 0; i < PRICE_LISTS; i++) {
            final String priceList = (PRICE_LIST_DEFAULT + i) + "";
            executor.execute(() -> {
                processRecordsForPriceList(priceList, recordsPerPriceList);
                latch.countDown();
            });

        }
        latch.await();
    }

    private void processRecordsForPriceList(final String priceList, final int numberOfRecords) {
        for (int i = 0; i < numberOfRecords; i++) {
            final Price price = buildPrice(i, priceList);
            priceUpdateProcessor.processPrice(Arrays.asList(price), MESSAGE_ID, IDOC_NUMBER);
        }
    }

    private Price buildPrice(final int index, final String priceList) {
        final LocalDate validFrom = LocalDate.now().plusDays(index * 2);
        final LocalDate validTo = LocalDate.now().plusDays((index * 2) + 1);
        return PriceFactory.getPriceWithNodeIdAndValidityDates(priceList, validFrom, validTo);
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
