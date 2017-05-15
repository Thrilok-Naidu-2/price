package com.marksandspencer.price.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;

@Configuration("MockConfig")
@ConfigurationProperties(prefix = "mocked")
public class MockConfig {

    @NotNull
    private Boolean data;

    public Boolean getData() {
        return data;
    }

    public void setData(final Boolean data) {
        this.data = data;
    }
}