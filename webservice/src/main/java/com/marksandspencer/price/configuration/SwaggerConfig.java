package com.marksandspencer.price.configuration;

import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.Arrays;

@Configuration
@EnableWebMvc
public class SwaggerConfig {

    @Value("${price.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${springdoc.stage.url}")
    private String stageUrl;

    @Value("${springdoc.stage.description}")
    private String description;


    @Bean
    public GlobalOpenApiCustomizer consumerTypeHeaderOpenApiCustomiser() {
        return openApi -> {
            openApi.setServers(Arrays.asList(new Server().url(stageUrl).description(description)));
            openApi.getPaths().values().stream().flatMap(pathItem -> pathItem.readOperations().stream())
                    .forEach(operation -> operation.addParametersItem(new HeaderParameter().name(appUuidKey).description("Transaction Id").required(false)));

        };
    }
}
