package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.BeforeAll;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
@DirtiesContext
public class PriceEventReconIntegrationTest {

    private final String i0882MessageForI0020 = "sample-i0882-for-i0020.xml";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Autowired
    private Listener listener;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.topic}")
    private String kafkaTopic;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void setUpTestData() {
        //setupStreamData();
        //setupPriceReconData();
    }

    @BeforeEach
    public void setUpBeforeTest() {
        template = buildKafkaTemplate();
    }

    @Test
    public void shouldSaveDataIntegrityResult() throws Exception {
        final String messageFromFile = FileUtils.readFile(i0882MessageForI0020);
        processMessage(kafkaTopic, messageFromFile);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(1);
        //assertPriceData();
    }

    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    protected void processMessage(String topic, String messageFromFile) throws Exception {

        putMessageOnKafka(topic, messageFromFile);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
        Thread.sleep(5000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }

}