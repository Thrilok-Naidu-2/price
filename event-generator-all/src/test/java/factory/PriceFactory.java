package factory;



import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;


public class PriceFactory {

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";


    public static final String IDOC_NO = "0000001973424154";

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/prices/v1";

    private static final String SUBJECT = "/api/prices/v1/retailPrice/";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.price.all";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static RawPriceEvent buildRawPriceEvent() {
        logger.info("building raw price event");
        RawPriceEvent rawPriceEvent = new RawPriceEvent();
        RawPriceEvent.ClusterTime clusterTime = new RawPriceEvent.ClusterTime();
        RawPriceEvent.ClusterTimeStamp clusterTimeStamp = new RawPriceEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawPriceEvent.setClusterTime(clusterTime);
        RawPriceEvent.DocumentKey documentKey = new RawPriceEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_ID);
        rawPriceEvent.setDocumentKey(documentKey);

        Price fullDocument = buildFullDocument();
        rawPriceEvent.setFullDocument(fullDocument);

        RawPriceEvent.IdData idData = new RawPriceEvent.IdData();
        idData.setData(DATA);
        rawPriceEvent.setId(idData);
        rawPriceEvent.setOperationType(OPERATION_TYPE);
        logger.info("Rawpriceevent "+rawPriceEvent);
        return rawPriceEvent;
    }

    private static Price buildFullDocument() {
        final Price price = new Price();
        price.setId(DEFAULT_PRODUCT_ID);
        return price;
    }


    public static PriceEvent buildPriceEvent() {
        PriceEvent priceEvent = new PriceEvent();
        priceEvent.setDatacontenttype(CONTENT_TYPE);
        priceEvent.setId(DATA);
        priceEvent.setIdoc(IDOC_NO);
        priceEvent.setSource(SOURCE);
        priceEvent.setSpecversion(SPEC_VERSION);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        priceEvent.setTime(instant);
        priceEvent.setType(TYPE);
        priceEvent.setSubject(SUBJECT);
        com.marksandspencer.extractor.domain.event.Price price = new com.marksandspencer.extractor.domain.event.Price();
        PriceEvent.Data data = new PriceEvent.Data();
        data.setPrice(price);
        priceEvent.setData(data);
        return priceEvent;
    }
}
