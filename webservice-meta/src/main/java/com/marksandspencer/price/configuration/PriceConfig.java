package com.marksandspencer.price.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;
import java.net.URI;

@Configuration("PriceMetaConfig")
@ConfigurationProperties(prefix = "price")
public class PriceConfig {
    @NotNull
    private String endpoint;

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

}
