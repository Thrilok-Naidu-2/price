package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Document(collection = "#{@applicationConfig.getPriceDataIntegrityResultCollectionName()}")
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
    @Indexed(name = "interfaceType_1")
    private InterfaceType interfaceType;

    @JsonProperty
    private long iDocCountInMongo;

    @JsonProperty
    private long iDocCountInSap;

    @JsonProperty
    private long countOfFoodsUpdate;

    @JsonProperty
    private long countOfCandHUpdate;

    @JsonProperty
    private long countOfOutletUpdate;

    @JsonProperty
    private List<String> missingIdocsInEs;

    @JsonProperty
    private List<String> missingMessagesInEs;

    @JsonProperty
    private List<String> additionalIDocsInMongo;

    @JsonProperty
    private  List<FilteredEventsQueryResultSet> missingEventsinEs;

    @JsonProperty
    private long prcDircCountInSap;

    @JsonProperty
    private long priceModifiedCountInSap;

    @JsonProperty
    private long eventCountInEs;

    @JsonProperty
    private List<String> siteNumInSap;

    @JsonProperty
    private List<String> priceListFromSiteNuminSap;

    @JsonProperty
    private List<String> changeIndicatorInSap;

    @JsonProperty
    private List<String> conditionTypeInSap;

    @JsonProperty
    private List<String> uomInSap;

    @JsonProperty
    private List<PriceQueryResultSet> priceDataSavedInDb;

    @JsonProperty
    private Map<String, String> iDocNumberPerSiteInSap;

    @JsonProperty
    private Map<String, String> iDocNumberPerNodeIdInMongo;

    @JsonProperty
    Map<String, Map<String, String>> iDocCountPerUomPerSiteInSap;

    @JsonProperty
    Map<String, Map<String, Integer>> iDocCountPerUomPerNodeIdInMongo;


    @JsonProperty
    @Indexed(name = "lastUpdated_1")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Indexed(name = "lastUpdatedSource_1")
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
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

    public List<String> getAdditionalIDocsInMongo() {
        return additionalIDocsInMongo;
    }

    public void setAdditionalIDocsInMongo(List<String> additionalIDocsInMongo) {
        this.additionalIDocsInMongo = additionalIDocsInMongo;
    }

    public List<String> getMissingMessagesInEs() {
        return missingMessagesInEs;
    }

    public void setMissingMessagesInEs(List<String> missingMessagesInEs) {
        this.missingMessagesInEs = missingMessagesInEs;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getOffset() {
        return offset;
    }

    public long getEventCountInEs() {
        return eventCountInEs;
    }

    public void setEventCountInEs(long eventCountInEs) {
        this.eventCountInEs = eventCountInEs;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public long getiDocCountInMongo() {
        return iDocCountInMongo;
    }

    public void setiDocCountInMongo(final long idocCountInMongo) {
        this.iDocCountInMongo = idocCountInMongo;
    }

    public long getiDocCountInSap() {
        return iDocCountInSap;
    }

    public void setiDocCountInSap(final long idocCountInSap) {
        this.iDocCountInSap = idocCountInSap;
    }

    public long getPrcDircCountInSap() {
        return prcDircCountInSap;
    }

    public void setPrcDircCountInSap(long prcDircCountInSap) {
        this.prcDircCountInSap = prcDircCountInSap;
    }

    public long getPriceModifiedCountInSap() {
        return priceModifiedCountInSap;
    }

    public void setPriceModifiedCountInSap(long priceModifiedCountInSap) {
        this.priceModifiedCountInSap = priceModifiedCountInSap;
    }

    public List<String> getSiteNumInSap() {
        return siteNumInSap;
    }

    public void setSiteNumInSap(List<String> siteNumInSap) {
        this.siteNumInSap = siteNumInSap;
    }


    public List<String> getChangeIndicatorInSap() {
        return changeIndicatorInSap;
    }

    public void setChangeIndicatorInSap(List<String> changeIndicatorInSap) {
        this.changeIndicatorInSap = changeIndicatorInSap;
    }

    public List<String> getConditionTypeInSap() {
        return conditionTypeInSap;
    }

    public void setConditionTypeInSap(List<String> conditionTypeInSap) {
        this.conditionTypeInSap = conditionTypeInSap;
    }


    public List<String> getUomInSap() {
        return uomInSap;
    }

    public void setUomInSap(List<String> uomInSap) {
        this.uomInSap = uomInSap;
    }

    public List<PriceQueryResultSet> getPriceDataSavedInDb() {
        return priceDataSavedInDb;
    }

    public void setPriceDataSavedInDb(List<PriceQueryResultSet> priceDataSavedInDb) {
        this.priceDataSavedInDb = priceDataSavedInDb;
    }

    public List<String> getPriceListFromSiteNuminSap() {
        return priceListFromSiteNuminSap;
    }

    public void setPriceListFromSiteNuminSap(List<String> priceListFromSiteNuminSap) {
        this.priceListFromSiteNuminSap = priceListFromSiteNuminSap;
    }

    public List<String> getMissingIdocsInEs() {
        return missingIdocsInEs;
    }

    public void setMissingIdocsInEs(List<String> missingIdocsInEs) {
        this.missingIdocsInEs = missingIdocsInEs;
    }

    public Map<String, String> getiDocNumberPerSiteInSap() {
        return iDocNumberPerSiteInSap;
    }

    public void setiDocNumberPerSiteInSap(Map<String, String> idocNumberPerSiteInSap) {
        this.iDocNumberPerSiteInSap = idocNumberPerSiteInSap;
    }

    public Map<String, String> getiDocNumberPerNodeIdInMongo() {
        return iDocNumberPerNodeIdInMongo;
    }

    public void setiDocNumberPerNodeIdInMongo(Map<String, String> idocNumberPerNodeIdInMongo) {
        this.iDocNumberPerNodeIdInMongo = idocNumberPerNodeIdInMongo;
    }

    public Map<String, Map<String, String>> getiDocCountPerUomPerSiteInSap() {
        return iDocCountPerUomPerSiteInSap;
    }

    public void setiDocCountPerUomPerSiteInSap(Map<String, Map<String, String>> idocCountPerUomPerSiteInSap) {
        this.iDocCountPerUomPerSiteInSap = idocCountPerUomPerSiteInSap;
    }

    public Map<String, Map<String, Integer>> getiDocCountPerUomPerNodeIdInMongo() {
        return iDocCountPerUomPerNodeIdInMongo;
    }

    public void setiDocCountPerUomPerNodeIdInMongo(Map<String, Map<String, Integer>> idocCountPerUomPerNodeIdInMongo) {
        this.iDocCountPerUomPerNodeIdInMongo = idocCountPerUomPerNodeIdInMongo;
    }

    public List<FilteredEventsQueryResultSet> getMissingEventsinEs() {
        return missingEventsinEs;
    }

    public void setMissingEventsinEs(List<FilteredEventsQueryResultSet> missingEventsinEs) {
        this.missingEventsinEs = missingEventsinEs;
    }

    public long getCountOfFoodsUpdate() {
        return countOfFoodsUpdate;
    }

    public void setCountOfFoodsUpdate(long countOfFoodsUpdate) {
        this.countOfFoodsUpdate = countOfFoodsUpdate;
    }

    public long getCountOfCandHUpdate() {
        return countOfCandHUpdate;
    }

    public void setCountOfCandHUpdate(long countOfCandHUpdate) {
        this.countOfCandHUpdate = countOfCandHUpdate;
    }

    public long getCountOfOutletUpdate() {
        return countOfOutletUpdate;
    }

    public void setCountOfOutletUpdate(long countOfOutletUpdate) {
        this.countOfOutletUpdate = countOfOutletUpdate;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult{"
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", offset='" + offset + '\''
                + ", interfaceType=" + interfaceType
                + ", eventCountInEs=" + eventCountInEs
                + ", iDocCountInMongo='" + iDocCountInMongo + '\''
                + ", iDocCountInSap='" + iDocCountInSap + '\''
                + ", missingIdocsInEs='" + missingIdocsInEs + '\''
                + ", missingMessagesInEs=" + missingMessagesInEs
                + ", additionalIDocsInMongo=" + additionalIDocsInMongo
                + ", missingEventsinEs='" + missingEventsinEs + '\''
                + ", countOfFoodsUpdate=" + countOfFoodsUpdate
                + ", countOfCandHUpdate=" + countOfCandHUpdate
                + ", countOfOutletUpdate=" + countOfOutletUpdate
                + ", lastUpdated=" + lastUpdated
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }
}
