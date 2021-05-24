package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.M031RecordFactory;
import com.marksandspencer.extractor.factory.M032RecordFactory;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.M031;
import com.marksandspencer.utils.middleware.domain.M032;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.metamodel.clazz.EntityDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("integrationTest")
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}", "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789"})
public class OutOfSequenceJsonPriceIntegrationTest {
    @Autowired
    private Listener listener;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private M031Service m031Service;

    @Autowired
    private M032Service m032Service;

    private static String articleNo = "000000060121084006";

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String JSON_SUB_DIRECTORY = "/json";

    private final String priceListPriceMessage = BASE_DIRECTORY + JSON_SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist.json";

    @Autowired
    public EmbeddedKafkaBroker embeddedKafka;

    @Value("#{'${kafka.topic.i2789}'.split(',')}")
    private List<String> i2789Topics;



    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<Price, String> template;

    final List<String> priceMessage = new ArrayList<>();

    private KafkaTemplate<Price, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

 //   @BeforeAll
/*    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");

        final Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }*/

    // Use this when testing in embedded mongo to put values into the lookup collection
    @BeforeEach
    public void setUpBeforeTest() {
        template = buildKafkaTemplate();
        prepareM031Service();
        prepareM032Service();
        preparePriceData();
    }

    private void prepareM031Service() {
        final List<M031.M031Record> recordList = new ArrayList<>();
        recordList.add(M031RecordFactory.buildPriceListRecord());
        recordList.add(M031RecordFactory.buildOrganisationRecord());

        m031Service.save(new ArrayList<M031.M031Record>(recordList));
    }

    private void prepareM032Service() {
        M032.M032Record record = M032RecordFactory.buildRecord();
        final List<M032.M032Record> recordList = new ArrayList<>();
        recordList.add(record);

        m032Service.save(new ArrayList<M032.M032Record>(recordList));
    }

    private void preparePriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }

    @AfterEach
    public void teardown() {
        priceRepository.deleteById(articleNo);
    }

    @Test
    public void shouldSaveOutOfSequencePrice() throws Exception {
        addMessageFromFile(priceListPriceMessage);
        processMessage(i2789Topics.get(0));
        assertResponseForPriceListPrice();
    }

    private void addMessageFromFile(final String message) throws Exception {
        final String messageFromFile = FileUtils.readFile(message);
        priceMessage.add(messageFromFile);
    }

    private void processMessage(String topic) throws Exception {
        for (String messageFromFile:priceMessage) {
            putMessageOnKafka(topic, messageFromFile);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            listener.resetLatch();
            Thread.sleep(5000);
        }
    }

    private void assertResponseForPriceListPrice() {
        final Price expectedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
        final Javers javers = 	JaversBuilder.javers()
                .registerEntity(new EntityDefinition(PriceHierarchy.class, "level", Arrays.asList("lastUpdatedEs")))
                .build();
        final Diff diff = javers.compare(expectedPrice, actualPrice);
        assertThat(diff.getChanges()).hasSize(0);
    }


    private Price findByArticleNo(final String productId) {
        return priceRepository.findByProductId(productId);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }
}
