package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware", "com.marksandspencer.extractor",
        "com.marksandspencer.utils.xstream"})
public class ApplicationConfig {

    @Value("${spring.data.mongodb.priceCollectionName}")
    private String priceCollectionName;

    @Value("${spring.data.mongodb.wholeSalePriceCollectionName}")
    private String wholeSalePriceCollectionName;

    @Value("${spring.data.mongodb.priceDataIntegrityCollectionName}")
    private String priceDataIntegrityCollectionName;

    @Value("${spring.data.mongodb.priceDataIntegrityResultCollectionName}")
    private String priceDataIntegrityResultCollectionName;

    @Value("${spring.data.mongodb.filteredPriceEventsCollectionName}")
    private String filteredPriceEventsCollectionName;

    @Bean
    public XStream i0882XStream() {
        XStream xstream = XStreamFactory.buildXStream(I0882Message.class);
        xstream.addPermission(NoTypePermission.NONE); //forbid everything
        xstream.allowTypes(new Class[] {I0882Message.class});
        return  xstream;
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:data-integrity.schema.json");
    }

    public String getPriceCollectionName() {
        return priceCollectionName;
    }

    public void setPriceCollectionName(String priceCollectionName) {
        this.priceCollectionName = priceCollectionName;
    }

    public String getWholeSalePriceCollectionName() {
        return wholeSalePriceCollectionName;
    }

    public void setWholesalePriceCollectionName(String wholeSalePriceCollectionName) {
        this.wholeSalePriceCollectionName = wholeSalePriceCollectionName;
    }

    public String getPriceDataIntegrityCollectionName() {
        return priceDataIntegrityCollectionName;
    }

    public void setPriceDataIntegrityCollectionName(String priceDataIntegrityCollectionName) {
        this.priceDataIntegrityCollectionName = priceDataIntegrityCollectionName;
    }

    public String getPriceDataIntegrityResultCollectionName() {
        return priceDataIntegrityResultCollectionName;
    }

    public void setPriceDataIntegrityResultCollectionName(String priceDataIntegrityResultCollectionName) {
        this.priceDataIntegrityResultCollectionName = priceDataIntegrityResultCollectionName;
    }

    public String getFilteredPriceEventsCollectionName() {
        return filteredPriceEventsCollectionName;
    }

    public void setFilteredPriceEventsCollectionName(String filteredPriceEventsCollectionName) {
        this.filteredPriceEventsCollectionName = filteredPriceEventsCollectionName;
    }
}
