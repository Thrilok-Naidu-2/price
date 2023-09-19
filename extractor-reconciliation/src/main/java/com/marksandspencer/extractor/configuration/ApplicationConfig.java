package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.GenericPriceMessage;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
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
@ComponentScan(value = {"com.marksandspencer.utils.middleware"})
public class ApplicationConfig {


    @Value("${spring.data.mongodb.priceDataIntegrityCollectionName}")
    private String priceDataIntegrityCollectionName;

    public String getPriceDataIntegrityCollectionName() {
        return priceDataIntegrityCollectionName;
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
    }

    @Bean
    public XStream genericPriceMessage() {
        XStream xStream = XStreamFactory.buildXStream(GenericPriceMessage.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {GenericPriceMessage.class, GenericPriceMessage.AssortmentList.class});
        return xStream;
    }

    @Bean
    public XStream i0165Message() {
        XStream xStream = XStreamFactory.buildXStream(I0165Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0165Message.class, I0165Message.Article.class});
        return xStream;
    }

}
