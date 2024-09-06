package com.marksandspencer.dataextract.configuration;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

@ConfigurationProperties("processing.parallelpriceextract")
@Configuration
public class ParallelExtractProcessingConfig  {

    private int maxHeartbeatAgeInSec;

    /**
     * The extract interval in hours. Before the expiry of this period an existing extract is retuned to the used while after that a new extract is initiated.
     */
    @NotNull
    private int extractInterval;

    @NotNull
    private String sizeTolerance;

    @NotNull
    private int priceListByStartDateExtractInterval;

    @NotNull
    private HashMap<String, Integer> extractIntervalMap;

    /**
     * The estimated time of creation of a new extract. Not an exact value just a best guess. It is set based on previous runs per environment. Depends on the used dataset and the machine/environment specification.
     */
    @NotNull
    private int estimatedTimeToCreateInSec;

    public int getMaxHeartbeatAgeInSec() {
        return maxHeartbeatAgeInSec;
    }

    public void setMaxHeartbeatAgeInSec(final int maxHeartbeatAgeInSec) {
        this.maxHeartbeatAgeInSec = maxHeartbeatAgeInSec;
    }

    public int getExtractInterval() {
        return extractInterval;
    }

    public String getSizeTolerance() {
        return sizeTolerance;
    }

    public void setSizeTolerance(String sizeTolerance) {
        this.sizeTolerance = sizeTolerance;
    }

    public void setExtractInterval(final int extractInterval) {
        this.extractInterval = extractInterval;
    }

    public int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    public void setEstimatedTimeToCreateInSec(final int estimatedTimeToCreateInSec) {
        this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
    }

    public int getPriceListByStartDateExtractInterval() {
        return priceListByStartDateExtractInterval;
    }

    public void setPriceListByStartDateExtractInterval(int priceListByStartDateExtractInterval) {
        this.priceListByStartDateExtractInterval = priceListByStartDateExtractInterval;
    }

    public HashMap<String, Integer> getExtractIntervalMap() {
        return extractIntervalMap;
    }

    public void setExtractIntervalMap(HashMap<String, Integer> extractIntervalMap) {
        this.extractIntervalMap = extractIntervalMap;
    }
}
