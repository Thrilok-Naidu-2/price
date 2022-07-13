package com.marksandspencer.extractor;

import com.marksandspencer.extractor.kafka.ksql.RetailPriceFullDocEventPullQuery;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import io.confluent.ksql.api.client.KsqlObject;
import io.confluent.ksql.api.client.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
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
@Testcontainers
@ActiveProfiles("dev")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class RetailPriceFullDocEventPullQueryAcceptanceTest {

    private static final File KSQLDB_COMPOSE_FILE = new File("src/acceptance/resources/docker/docker-compose.yml");

    private static final String CREATE_STREAM = "CREATE STREAM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM  "+
            "( idoc VARCHAR, productId VARCHAR ) WITH (kafka_topic='test_topic', PARTITIONS=1, VALUE_FORMAT='JSON');";

    private static final String KSQLDB_SERVER_HOST = "localhost";
    private static final int KSQLDB_SERVER_PORT = 8088;

    @Container
    public static DockerComposeContainer dockerComposeContainer =
            new DockerComposeContainer<>(KSQLDB_COMPOSE_FILE)
                    .withServices("zookeeper", "broker", "ksqldb-server")
                    .withExposedService("ksqldb-server", 8088,
                            Wait.forHealthcheck().withStartupTimeout(Duration.ofMinutes(5)))
                    .withLocalCompose(true);

    //@Autowired
    Client client;

    @Autowired
    RetailPriceFullDocEventPullQuery retailPriceFullDocEventPullQuery;


    @BeforeEach
    void setup() {
        ClientOptions options = ClientOptions.create()
                .setHost(KSQLDB_SERVER_HOST)
                .setPort(KSQLDB_SERVER_PORT);
        client = Client.create(options);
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

        Map<String, Object> properties = new HashMap<>();
        properties.put("ksql.query.pull.table.scan.enabled","true");
        properties.put("auto.offset.reset", "earliest");

        client.executeStatement(CREATE_STREAM, properties).get();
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
        given().ignoreExceptions()
                .await().atMost(Duration.ofMinutes(1))
                .untilAsserted(() -> {
                    // it may be possible that the materialized view is not updated with sample data yet
                    // so ignore TimeoutException and try again
                    List<Row> streamData = client.executeQuery("SELECT * FROM RETAIL_PRICE_FULL_DOC_EVENTS_STREAM;", properties)
                            .get(10, TimeUnit.SECONDS);

                    System.out.println(streamData);
                });


    }

    public CompletableFuture<Void> insert(Collection<KsqlObject> rows) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("RETAIL_PRICE_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new)
        );
    }
    public static String join ( String[] arrayOfString ) {
        return Arrays.asList(arrayOfString)
                .stream()
                .map(x -> x)
                .collect(Collectors.joining(","));
    }
}
