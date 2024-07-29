package com.marksandspencer.price.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration("PriceConfig")
@ConfigurationProperties(prefix = "price")
public class PriceConfig {

    @Value("#{'${price.minpricenodeid}'.split(',')}")
    private List<String> minpricenodeid;

    @Value("${endpoints.effectiveFrom.maximumDays}")
    private int maximumDaysForEffectiveFrom;

    @Value("${endpoints.futurePrice.maximumDays}")
    private int maximumDaysForFuturePrice;

    public List<String> getMinpricenodeid() {
        return minpricenodeid;
    }

    public void setMinpricenodeid(List<String> minpricenodeid) {
        this.minpricenodeid = minpricenodeid;
    }


    public int getMaximumDaysForEffectiveFrom() {
        return maximumDaysForEffectiveFrom;
    }

    public void setMaximumDaysForEffectiveFrom(int maximumDaysForEffectiveFrom) {
        this.maximumDaysForEffectiveFrom = maximumDaysForEffectiveFrom;
    }

    public int getMaximumDaysForFuturePrice() {
        return maximumDaysForFuturePrice;
    }

    public void setMaximumDaysForFuturePrice(final int maximumDaysForFuturePrice) {
        this.maximumDaysForFuturePrice = maximumDaysForFuturePrice;
    }
}
