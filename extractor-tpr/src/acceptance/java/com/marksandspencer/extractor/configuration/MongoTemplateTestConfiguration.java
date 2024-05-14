package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.converter.LongToInstantConverter;
import com.marksandspencer.extractor.converter.LongToLocalDateConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.stereotype.Component;


@Component
@Profile("acceptanceTest")
public class MongoTemplateTestConfiguration extends AbstractMongoClientConfiguration {

    @Autowired
    public ApplicationConfig applicationConfig;

    @Override
    protected void configureConverters(MongoCustomConversions.MongoConverterConfigurationAdapter adapter) {
        adapter.registerConverter(new LongToInstantConverter());
        adapter.registerConverter(new LongToLocalDateConverter());
    }

    @Override
    protected String getDatabaseName() {
        return applicationConfig.getDatabase();
    }
}
