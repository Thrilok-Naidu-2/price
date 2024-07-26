package com.marksandspencer.extractor.kafka.ksql;

import com.marksandspencer.extractor.domain.enums.InterfaceType;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PriceFullDocEventPullQuery {

    public static final String PULL_QUERY_SQL_1 = "SELECT IDOC, PRODUCTID FROM ";

    public static final String PULL_QUERY_SQL_2 = " WHERE ROWTIME > ";

    public static final String PULL_QUERY_SQL_3 = " AND IDOC IS NOT NULL";

    public static final String PULL_QUERY_SQL_4 = ";";

    public static final String PRICE_IDOC = "IDOC";

    public static final String PRODUCT_ID = "PRODUCTID";

    @Value("${ksqlDB.i0020i0165EventStream}")
    private String i0020i0165EventStream;

    @Value("${ksqlDB.i0036EventStream}")
    private String i0036EventStream;

    @Value("${ksqlDB.eventWindowInHours}")
    private int eventWindowInHours;

    @Autowired
    Client ksqlDbClient;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public Map<String, List<String>> getRetailPriceFullDocEvents(String interfaceName) {

        long startTime = Instant.now().minus(eventWindowInHours, ChronoUnit.HOURS).toEpochMilli();
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1)
                .append(InterfaceType.I0036.value().equals(interfaceName) ? i0036EventStream : i0020i0165EventStream)
                .append(PULL_QUERY_SQL_2).append(startTime)
                .append(PULL_QUERY_SQL_3)
                .append(PULL_QUERY_SQL_4).toString();
        Map<String, List<String>> streamDataMap = new HashMap<>();
        try {
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> streamData = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            streamDataMap = streamData.stream().map(row -> row.asObject()).collect(
                    Collectors
                            .groupingBy(
                                    obj -> obj.getString(PRICE_IDOC),
                                    Collectors
                                            .mapping(
                                                    obj1 -> obj1.getString(PRODUCT_ID),
                                                    Collectors
                                                            .toList())));
        } catch (Exception e) {
            logger.error("Event recon failed", e);
            Thread.currentThread().interrupt();
        }
        logger.info("streamDataMap size: {}" , streamDataMap.size());
        return streamDataMap;
    }
}
