package com.marksandspencer.extractor;

import com.marksandspencer.extractor.kafka.ksql.RetailPriceFullDocEventPullQuery;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.KsqlObject;
import io.confluent.ksql.api.client.Row;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.awaitility.Awaitility.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class PriceEventReconAcceptanceTest {

    @Autowired
    Client client;

    @Autowired
    RetailPriceFullDocEventPullQuery retailPriceFullDocEventPullQuery;

    @BeforeAll
    public void setUpData() throws ExecutionException, InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put("idoc", "001")
                        .put("productId", "100"),
                new KsqlObject().put("idoc", "002")
                        .put("productId", "200"),
                new KsqlObject().put("idoc", "003")
                        .put("productId", "300"));
        insert(rows).join();
        //rows.stream()
        //  .map(row -> client.insertInto("RETAIL_PRICE_FULL_DOC_EVENTS_STREAM", row));

        //List<Row> streamData = client.executeQuery("SELECT * FROM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM;", properties).get();

    }

    @Test
    public void testPriceEventRecon()  {
        System.out.println("Start Setup Test");
        Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
        //properties.put("ksql.query.pull.table.scan.enabled","true");
        //properties.put("auto.offset.reset", "earliest");
        long startTime = Instant.now().minus(1, ChronoUnit.HOURS).toEpochMilli();
        given().ignoreExceptions()
                .await().atMost(Duration.ofMinutes(5))
                .untilAsserted(() -> {
                    // it may be possible that the materialized view is not updated with sample data yet
                    // so ignore TimeoutException and try again
                    List<Row> streamData = client.executeQuery("SELECT * FROM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM WHERE ROWTIME > " + startTime + ";", properties)
                            .get(10, TimeUnit.SECONDS);

                    System.out.println(streamData);
                });
        System.out.println("End Setup Test");
        //   Map<String, List<String>> events = retailPriceFullDocEventPullQuery.getRetailPriceFullDocEvents("I0020");
        //   System.out.println(events);
    }



    private CompletableFuture<Void> insert(Collection<KsqlObject> rows) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("RETAIL_PRICE_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new)
        );
    }
}
