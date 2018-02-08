package com.marksandspencer.dataextract.configuration;

import org.hibernate.validator.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;
import java.net.URI;

@Configuration("PriceConfig")
@ConfigurationProperties(prefix = "price")
public class PriceConfig {
    @NotNull
    private String endpoint;

    @NotBlank
    private String apiKey;

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

    public void setApiKey(final String key) {
        this.apiKey = key;
    }

    public String getApiKey() {
        return apiKey;
    }
}
