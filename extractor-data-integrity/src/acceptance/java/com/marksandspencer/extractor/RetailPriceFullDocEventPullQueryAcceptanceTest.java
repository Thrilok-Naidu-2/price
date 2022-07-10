package com.marksandspencer.extractor;

import com.marksandspencer.extractor.kafka.ksql.RetailPriceFullDocEventPullQuery;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import io.confluent.ksql.api.client.KsqlObject;
import io.confluent.ksql.api.client.Row;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Testcontainers
@ActiveProfiles("acceptanceTest")
public class RetailPriceFullDocEventPullQueryAcceptanceTest {

    private static final File KSQLDB_COMPOSE_FILE = new File("src/acceptance/resources/docker-compose.yml");

    private static final String CREATE_STREAM = "CREATE STREAM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM  "+
            "( idoc VARCHAR, productId VARCHAR ) WITH (kafka_topic='test_topic', PARTITIONS=1, VALUE_FORMAT='JSON');";

    //@Autowired
    //Client client;

    @Autowired
    RetailPriceFullDocEventPullQuery retailPriceFullDocEventPullQuery;


    @Container
    public static DockerComposeContainer dockerComposeContainer =
            new DockerComposeContainer<>(KSQLDB_COMPOSE_FILE)
                    .withServices("zookeeper", "broker", "ksqldb-server")
                    .withExposedService("ksqldb-server", 8088,
                            Wait.forHealthcheck().withStartupTimeout(Duration.ofMinutes(5)))
                    .withLocalCompose(true);

    @BeforeAll
    public void beforeAll() {
        dockerComposeContainer.start();
    }

    @AfterAll
    public void afterAll() {
        dockerComposeContainer.stop();
    }

    @Test
    public void testRetailPriceFullDocEventPullQuery()  {

        try {
            setUpData();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }


        //   Map<String, List<String>> events = retailPriceFullDocEventPullQuery.getRetailPriceFullDocEvents("I0020");
     //   System.out.println(events);
    }

    private void setUpData() throws ExecutionException, InterruptedException {
        ClientOptions options = ClientOptions.create()
                .setHost("localhost")
                .setPort(8088);
        Client client = Client.create(options);

        Map<String, Object> properties = new HashMap<>();
        properties.put("ksql.query.pull.table.scan.enabled","true");
        properties.put("auto.offset.reset", "earliest");

        client.executeStatement(CREATE_STREAM, properties).get();
        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put("idoc", "001")
                        .put("productId", "1"),
                new KsqlObject().put("idoc", "002")
                        .put("productId", "2"),
                new KsqlObject().put("idoc", "003")
                        .put("productId", "3"));
        //rows.stream()
              //  .map(row -> client.insertInto("RETAIL_PRICE_FULL_DOC_EVENTS_STREAM", row));
        CompletableFuture<Void> result = CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("RETAIL_PRICE_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new));

            List<Row> streamData = client.executeQuery("SELECT * FROM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM;", properties).get();

    }


}
