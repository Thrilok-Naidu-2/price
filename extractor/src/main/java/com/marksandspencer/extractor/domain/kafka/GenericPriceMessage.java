package com.marksandspencer.extractor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class GenericPriceMessage implements PriceMessage {

    @XStreamAlias("Header")
    public Header header;

    @XStreamAlias("Payload")
    public Payload payload;

    @XStreamAlias("AssortmentList")
    public static class AssortmentList implements PricedArticle {

        @XStreamAlias("SiteNo")
        public String siteNo;

        @XStreamAlias("ArticleNo")
        public String articleNo;

        @XStreamImplicit
        public List<Uom> uoms;

        @XStreamAlias("BaseUoM")
        public String baseUom;

        @XStreamAlias("AssortListChangeInd")
        public String assortmentListChangeIndicator;

        @XStreamAlias("UnitTypeCode")
        public String unitTypeCode;

        public String getSiteNo() {
            return siteNo;
        }

        public void setSiteNo(final String siteNo) {
            this.siteNo = siteNo;
        }

        public String getArticleNo() {
            return articleNo;
        }

        public void setArticleNo(final String articleNo) {
            this.articleNo = articleNo;
        }

        public List<Uom> getUoms() {
            return uoms;
        }

        public void setUoms(final List<Uom> uoms) {
            this.uoms = uoms;
        }

        public String getBaseUom() {
            return baseUom;
        }

        public void setBaseUom(final String baseUom) {
            this.baseUom = baseUom;
        }

        public String getAssortmentListChangeIndicator() {
            return assortmentListChangeIndicator;
        }

        public void setAssortmentListChangeIndicator(final String assortmentListChangeIndicator) {
            this.assortmentListChangeIndicator = assortmentListChangeIndicator;
        }

        public String getUnitTypeCode() {
            return unitTypeCode;
        }

        public void setUnitTypeCode(String unitTypeCode) {
            this.unitTypeCode = unitTypeCode;
        }

    }

    @XStreamAlias("UoM")
    public static class Uom implements UnitOfPrice {

        @XStreamAlias("UoM")
        public String uom;


        @XStreamImplicit
        public List<Condition> conditions;

        public String getUom() {
            return uom;
        }

        public void setUom(final String uom) {
            this.uom = uom;
        }

        public List<Condition> getConditions() {
            return conditions;
        }

        public void setConditions(final List<Condition> conditions) {
            this.conditions = conditions;
        }
    }

    @XStreamAlias("UoMCondition")
    public static class Condition implements PriceCondition {

        @XStreamAlias("CondType")
        public String conditionType;

        @XStreamAlias("ValidFromDate")
        public String validFromDate;

        @XStreamAlias("ValidToDate")
        public String validToDate;

        @XStreamImplicit
        public List<ConditionValue> conditionValues;

        @XStreamAlias("MarkDownInd")
        public String markdownIndicator;

        public String getConditionType() {
            return conditionType;
        }

        public void setConditionType(final String conditionType) {
            this.conditionType = conditionType;
        }

        public String getValidFromDate() {
            return validFromDate;
        }

        public void setValidFromDate(final String validFromDate) {
            this.validFromDate = validFromDate;
        }

        public String getValidToDate() {
            return validToDate;
        }

        public void setValidToDate(final String validToDate) {
            this.validToDate = validToDate;
        }

        public List<ConditionValue> getConditionValues() {
            return conditionValues;
        }

        public void setConditionValues(final List<ConditionValue> conditionValues) {
            this.conditionValues = conditionValues;
        }

        public String getMarkdownIndicator() {
            return markdownIndicator;
        }

        public void setMarkdownIndicator(final String markdownIndicator) {
            this.markdownIndicator = markdownIndicator;
        }

    }

    @XStreamAlias("UoMConditionValue")
    public static class ConditionValue implements PriceConditionValue {

        @XStreamAlias("Amount")
        public String amount;

        @XStreamAlias("CurrencyKey")
        public String currencyKey;

        @XStreamAlias("Quantity")
        public String quantity;

        public String getAmount() {
            return amount;
        }

        public void setAmount(final String amount) {
            this.amount = amount;
        }

        public String getCurrencyKey() {
            return currencyKey;
        }

        public void setCurrencyKey(final String currencyKey) {
            this.currencyKey = currencyKey;
        }

        public String getQuantity() {
            return quantity;
        }

        public void setQuantity(String quantity) {
            this.quantity = quantity;
        }

    }

    public static class Payload {

        @XStreamImplicit
        public List<AssortmentList> assortmentList;

        public List<AssortmentList> getAssortmentList() {
            return assortmentList;
        }

        public void setAssortmentList(final List<AssortmentList> assortmentList) {
            this.assortmentList = assortmentList;
        }

    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        public Instant createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final Instant createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }
    }


    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }


    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public String getMessageId() {
        return header == null ? null : header.getMessageId();
    }

    public Instant getCreatedAt() {
        return header == null ? null : header.getCreatedAt();
    }

    public List<? extends PricedArticle> getPricedArticles() {
        return payload == null ? null : payload.getAssortmentList();
    }
}