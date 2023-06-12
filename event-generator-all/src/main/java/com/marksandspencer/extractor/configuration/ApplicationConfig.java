package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;



@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor", "com.marksandspencer.utils.enumconverters" })
public class ApplicationConfig {

	@Value("${mongoEventFlow.isEnabled}")
	private Boolean isMongoEventFlowEnabled;

	@Value("${include-full-doc-on-update:false}")
	private boolean includeFullDocOnUpdate;

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	public boolean isIncludeFullDocOnUpdate() {
		return includeFullDocOnUpdate;
	}

	public Boolean isMongoEventFlowEnabled() {
		return isMongoEventFlowEnabled;
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
	}

//	@Bean
//	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory, MongoMappingContext context,
//									   EnumToStringConverter enumToStringConverter,
//									   EnumConverterFactory converterFactory) {
//
//		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);
//
//		mappingMongoConverter.setCustomConversions(new CustomConversions(CustomConversions.StoreConversions.NONE, Arrays.asList(enumToStringConverter, converterFactory)));
//
//		MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
//		mappingMongoConverter.afterPropertiesSet();
//
//		return mongoTemplate;
//	}

	public String getCollectionName() {
		return collectionName;
	}

}