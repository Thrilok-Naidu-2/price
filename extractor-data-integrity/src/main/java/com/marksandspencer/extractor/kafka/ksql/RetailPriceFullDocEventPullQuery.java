package com.marksandspencer.extractor.kafka.ksql;

import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.Row;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Component
public class RetailPriceFullDocEventPullQuery {

    public static final String PULL_QUERY_SQL_1 = "select 'Y' from RETAIL_PRICE_FULL_DOC_EVENTS_STREAM where IDOC = '";

    public static final String PULL_QUERY_SQL_2 = "' and PRODUCTID = '";

    public static final String PULL_QUERY_SQL_3 = "' and NODEID = '";

    public static final String PULL_QUERY_SQL_4 = "' and ROWTIME > ";

    public static final String PULL_QUERY_SQL_5 = " and ROWTIME < ";

    public static final String PULL_QUERY_SQL_6 = " LIMIT 1;";

    public static final String PRICE_IDOC = "priceIdoc";

    public static final String PRODUCT_ID = "productId";

    public static final String NODE_ID = "nodeId";

    @Autowired
    Client ksqlDbClient;

//    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public boolean isEventPresentInKafkaStream(PriceQueryResultSet priceQueryResult, long startTime, long endTime) {

        boolean isEventPresent = false;
        String pullQuerySql = new StringBuilder(PULL_QUERY_SQL_1).append(priceQueryResult.getIdocNumber())
                .append(PULL_QUERY_SQL_2).append(priceQueryResult.getProductId().get(0))
                .append(PULL_QUERY_SQL_3).append(priceQueryResult.getNodeId().get(0))
                .append(PULL_QUERY_SQL_4).append(startTime)
                .append(PULL_QUERY_SQL_5).append(endTime).append(PULL_QUERY_SQL_6).toString();
        try {
            /*MDC.put(PRICE_IDOC, priceQueryResult.getIdocNumber());
            MDC.put(PRODUCT_ID, priceQueryResult.getProductId().get(0));
            MDC.put(NODE_ID, priceQueryResult.getNodeId().get(0));*/
            Map<String, Object> properties = Collections.singletonMap("auto.offset.reset", "earliest");
            List<Row> resultSet = ksqlDbClient.executeQuery(pullQuerySql, properties).get();
            isEventPresent = resultSet.isEmpty() ? false : true;
     //       logger.debug("isEventPresent:" + isEventPresent);
            return isEventPresent;
        } catch (ExecutionException | InterruptedException e) {
   //         logger.error("Event recon failed", e);
        } /*finally {
            MDC.remove(PRICE_IDOC);
            MDC.remove(PRODUCT_ID);
            MDC.remove(NODE_ID);
        }*/
        return isEventPresent;
    }
}
