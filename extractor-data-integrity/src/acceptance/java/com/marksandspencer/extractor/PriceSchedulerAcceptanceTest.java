package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class PriceSchedulerAcceptanceTest {

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");


    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());

    }

    @BeforeEach
    public void setup() throws IOException {
        dataIntegrityRepository.save(createDataIntegrityResultForScheduler());
    }

    @AfterEach
    public void tearDown() {
        dataIntegrityRepository.deleteAll();
    }


    @Test
    public void testDataIntegrityScheduler() {
        List<DataIntegrityResult> dataIntegrityResultsList = dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC));
        assertEquals(1, dataIntegrityResultsList.size());
    }

    private DataIntegrityResult createDataIntegrityResultForScheduler() {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setSourceTransactionId("WBBDLD05" + "_" + "0000001261206555");
        dataIntegrityResult.setInterfaceType(InterfaceType.I0020);
        dataIntegrityResult.setLastUpdatedSource(lastUpdated);
        return dataIntegrityResult;
    }

}
