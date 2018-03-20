package com.marksandspencer.processor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class I0165Message {

    @XStreamAlias("Header")
    private I0165Message.Header header;


    @XStreamAlias("Payload")
    private I0165Message.Payload payload;

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }


    @XStreamAlias("Article")
    public static class Article {

        @XStreamAlias("SiteNo")
        private String siteNo;

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamImplicit
        private List<I0165Message.Uom> uom;

        @XStreamAlias("BaseUOM")
        private String baseUom;

        @XStreamAlias("AssortListChangeInd")
        private String assortmentListChangeIndicator;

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

        public List<Uom> getUom() {
            return uom;
        }

        public void setUom(final List<Uom> uom) {
            this.uom = uom;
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
    }

    @XStreamAlias("UOM")
    public static class Uom {

        @XStreamAlias("StdUOM")
        private String stdUom;

        @XStreamImplicit
        private List<I0165Message.Promotion> promotion;

        public String getStdUom() {
            return stdUom;
        }

        public void setStdUom(final String stdUom) {
            this.stdUom = stdUom;
        }

        public List<Promotion> getPromotion() {
            return promotion;
        }

        public void setPromotion(final List<Promotion> promotion) {
            this.promotion = promotion;
        }

    }

    @XStreamAlias("Promotion")
    public static class Promotion {

        @XStreamAlias("ConditionType")
        private String conditionType;

        @XStreamAlias("ValidFromDate")
        private String validFromDate;

        @XStreamAlias("ValidToDate")
        private String validToDate;

        @XStreamImplicit
        private List<I0165Message.Price> prices;

        @XStreamAlias("MarkDownInd")
        private String markdownIndicator;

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

        public List<Price> getPrices() {
            return prices;
        }

        public void setPrices(final List<Price> prices) {
            this.prices = prices;
        }

        public String getMarkdownIndicator() {
            return markdownIndicator;
        }

        public void setMarkdownIndicator(final String markdownIndicator) {
            this.markdownIndicator = markdownIndicator;
        }

    }

    @XStreamAlias("Price")
    public static class Price {

        @XStreamAlias("SellingPrice")
        private String sellingPrice;

        @XStreamAlias("ConditionPricingUnit")
        private String conditionPricingUnit;

        @XStreamAlias("CurrencyCode")
        private String currencyCode;

        public String getSellingPrice() {
            return sellingPrice;
        }

        public void setSellingPrice(final String sellingPrice) {
            this.sellingPrice = sellingPrice;
        }

        public String getConditionPricingUnit() {
            return conditionPricingUnit;
        }

        public void setConditionPricingUnit(final String conditionPricingUnit) {
            this.conditionPricingUnit = conditionPricingUnit;
        }

        public String getCurrencyCode() {
            return currencyCode;
        }

        public void setCurrencyCode(final String currencyCode) {
            this.currencyCode = currencyCode;
        }

    }

    public static class Payload {

        @XStreamAlias("Pricing")
        private I0165Message.Pricing pricing;

        public Pricing getPricing() {
            return pricing;
        }

        public void setPricing(final Pricing pricing) {
            this.pricing = pricing;
        }
    }

    public static class Pricing {

        @XStreamImplicit
        private List<I0165Message.Article> articles;

        public List<Article> getArticles() {
            return articles;
        }

        public void setArticles(final List<Article> articles) {
            this.articles = articles;
        }
    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private Instant createdAt;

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

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }
    }
}

