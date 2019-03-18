package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.price.domain.enums.InterfaceType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Document(collection = "#{@applicationConfig.getCollectionName()}")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;


    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private InterfaceType interfaceType;

    @JsonProperty
    private String iDocCountInMongo;

    @JsonProperty
    private String iDocCountInSap;

    @JsonProperty
    private List<String> additionalIDocsInSap;

    @JsonProperty
    private List<String> additionalIDocsInMongo;

    @JsonProperty
    private String singleOrSsArticleCountInSap;

    @JsonProperty
    private String singleOrSsArticleCountInMongo;

    @JsonProperty
    private List<String> additionalSingleOrSsArticlesInSap;

    @JsonProperty
    private List<String> additionalSingleOrSsArticlesInMongo;

    @JsonProperty
    private String varArticleCountInMongo;

    @JsonProperty
    private String varArticleCountInSap;

    @JsonProperty
    private List<String> additionalVarArticlesInSap;

    @JsonProperty
    private List<String> additionalVarArticlesInMongo;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate lastUpdated;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(final Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(final Instant endTime) {
        this.endTime = endTime;
    }


    public InterfaceType getInterfaceType() {
        return interfaceType;
    }

    public void setInterfaceType(final InterfaceType interfaceType) {
        this.interfaceType = interfaceType;
    }

    public String getiDocCountInMongo() {
        return iDocCountInMongo;
    }

    public void setiDocCountInMongo(final String iDocCountInMongo) {
        this.iDocCountInMongo = iDocCountInMongo;
    }

    public String getiDocCountInSap() {
        return iDocCountInSap;
    }

    public void setiDocCountInSap(final String iDocCountInSap) {
        this.iDocCountInSap = iDocCountInSap;
    }

    public List<String> getAdditionalIDocsInSap() {
        return additionalIDocsInSap;
    }

    public void setAdditionalIDocsInSap(final List<String> additionalIDocsInSap) {
        this.additionalIDocsInSap = additionalIDocsInSap;
    }

    public List<String> getAdditionalIDocsInMongo() {
        return additionalIDocsInMongo;
    }

    public void setAdditionalIDocsInMongo(final List<String> additionalIDocsInMongo) {
        this.additionalIDocsInMongo = additionalIDocsInMongo;
    }

    public List<String> getAdditionalVarArticlesInSap() {
        return additionalVarArticlesInSap;
    }

    public void setAdditionalVarArticlesInSap(final List<String> additionalVarArticlesInSap) {
        this.additionalVarArticlesInSap = additionalVarArticlesInSap;
    }

    public List<String> getAdditionalVarArticlesInMongo() {
        return additionalVarArticlesInMongo;
    }

    public void setAdditionalVarArticlesInMongo(final List<String> additionalVarArticlesInMongo) {
        this.additionalVarArticlesInMongo = additionalVarArticlesInMongo;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getVarArticleCountInMongo() {
        return varArticleCountInMongo;
    }

    public void setVarArticleCountInMongo(final String varArticleCountInMongo) {
        this.varArticleCountInMongo = varArticleCountInMongo;
    }

    public String getVarArticleCountInSap() {
        return varArticleCountInSap;
    }

    public void setVarArticleCountInSap(final String varArticleCountInSap) {
        this.varArticleCountInSap = varArticleCountInSap;
    }

    public String getSingleOrSsArticleCountInMongo() {
        return singleOrSsArticleCountInMongo;
    }

    public void setSingleOrSsArticleCountInMongo(final String singleOrSsArticleCountInMongo) {
        this.singleOrSsArticleCountInMongo = singleOrSsArticleCountInMongo;
    }

    public String getSingleOrSsArticleCountInSap() {
        return singleOrSsArticleCountInSap;
    }

    public void setSingleOrSsArticleCountInSap(final String singleOrSsArticleCountInSap) {
        this.singleOrSsArticleCountInSap = singleOrSsArticleCountInSap;
    }

    public List<String> getAdditionalSingleOrSsArticlesInSap() {
        return additionalSingleOrSsArticlesInSap;
    }

    public void setAdditionalSingleOrSsArticlesInSap(final List<String> additionalSingleOrSsArticlesInSap) {
        this.additionalSingleOrSsArticlesInSap = additionalSingleOrSsArticlesInSap;
    }

    public List<String> getAdditionalSingleOrSsArticlesInMongo() {
        return additionalSingleOrSsArticlesInMongo;
    }

    public void setAdditionalSingleOrSsArticlesInMongo(final List<String> additionalSingleOrSsArticlesInMongo) {
        this.additionalSingleOrSsArticlesInMongo = additionalSingleOrSsArticlesInMongo;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("startTime", startTime)
                .append("endTime", endTime)
                .append("sourceTransactionId", sourceTransactionId)
                .append("offset", offset)
                .append("interfaceType", interfaceType)
                .append("iDocCountInMongo", iDocCountInMongo)
                .append("iDocCountInSap", iDocCountInSap)
                .append("additionalIDocsInSap", additionalIDocsInSap)
                .append("additionalIDocsInMongo", additionalIDocsInMongo)
                .append("singleOrSArticleCountInSap", singleOrSsArticleCountInSap)
                .append("singleOrSArticleCountInMongo", singleOrSsArticleCountInMongo)
                .append("additionalSingleOrSArticlesInSap", additionalSingleOrSsArticlesInSap)
                .append("additionalSingleOrSArticlesInMongo", additionalSingleOrSsArticlesInMongo)
                .append("varArticleCountInMongo", varArticleCountInMongo)
                .append("varArticleCountInSap", varArticleCountInSap)
                .append("additionalVarArticlesInSap", additionalVarArticlesInSap)
                .append("additionalVarArticlesInMongo", additionalVarArticlesInMongo)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .toString();
    }
}
