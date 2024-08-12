package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.GenericPriceMessage;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableScheduling
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware"})
public class ApplicationConfig  {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.filteredPriceEventsCollectionName}")
    private String filteredPriceEventsCollectionName;

    @NotNull
    @Value("${spring.data.mongodb.database}")
    private String database;

    public String getCollectionName() {
        return collectionName;
    }

    public String getFilteredPriceEventsCollectionName() {
        return filteredPriceEventsCollectionName;
    }

    public String getDatabase() {
        return database;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
    }

    @Bean
    public XStream genericPriceMessage() {
        XStream xstream = XStreamFactory.buildXStream(GenericPriceMessage.class);
        xstream.addPermission(NoTypePermission.NONE); //forbid everything
        xstream.allowTypes(new Class[] {GenericPriceMessage.class, GenericPriceMessage.AssortmentList.class, GenericPriceMessage.Uom.class,
                                        GenericPriceMessage.Condition.class, GenericPriceMessage.ConditionValue.class, I0020Message.class, I0036Message.class});
        return xstream;
    }

    @Bean
    public XStream i0165Message() {
        XStream xstream = XStreamFactory.buildXStream(I0165Message.class);
        xstream.addPermission(NoTypePermission.NONE); //forbid everything
        xstream.allowTypes(new Class[] {I0165Message.class, I0165Message.Article.class, I0165Message.Uom.class, I0165Message.Promotion.class, I0165Message.Price.class});
        return xstream;
    }



}
