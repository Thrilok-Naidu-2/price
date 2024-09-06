package com.marksandspencer.extractor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class I0165Message implements PriceMessage {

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
    public static class Article implements PricedArticle {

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

        @XStreamAlias("UnitTypeCode")
        public String unitTypeCode;

        @XStreamAlias("AssortmentTypeInd")
        public String assortmentTypeInd;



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
            return uom;
        }

        public String getAssortmentListType() {
            return assortmentTypeInd;
        }

        public void setAssortmentTypeInd(String assortmentTypeInd) {
            this.assortmentTypeInd = assortmentTypeInd;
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

        public String getUnitTypeCode() {
            return unitTypeCode;
        }

        public void setUnitTypeCode(String unitTypeCode) {
            this.unitTypeCode = unitTypeCode;
        }

    }

    @XStreamAlias("UOM")
    public static class Uom implements UnitOfPrice {

        @XStreamAlias("StdUOM")
        private String stdUom;

        @XStreamAlias("OrderToBaseUnitNumer")
        private String orderToBaseUnitNumer;

        @XStreamAlias("OrderToBaseUnitDenom")
        private String orderToBaseUnitDenom;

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

        public String getUom() {
            return stdUom;
        }

        public List<Promotion> getConditions() {
            return promotion;
        }

        public String getUomConvNumerator() {
            return orderToBaseUnitNumer;
        }

        public void setUomConvNumerator(final String orderToBaseUnitNumer) {
            this.orderToBaseUnitNumer = orderToBaseUnitNumer;
        }

        public String getUomConvDenominator() {
            return orderToBaseUnitDenom;
        }

        public void setUomConvDenominator(final String orderToBaseUnitDenom) {
            this.orderToBaseUnitDenom = orderToBaseUnitDenom;
        }
    }


    @XStreamAlias("Promotion")
    public static class Promotion implements PriceCondition {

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

        @XStreamAlias("PromoNo")
        private String promoNo;

        @XStreamAlias("PromotionDescription")
        private String promotionDescription;

        @XStreamAlias("PromotionDeactivationIndicator")
        private String promotionDeactivationIndicator;

        @XStreamAlias("TPRtype")
        private String tprType;

        @XStreamAlias("TPRtypeDescription")
        private String tprDescription;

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

        public List<I0165Message.Price> getConditionValues() {
            return prices;
        }

        public String getPromotion() {
            return promoNo;
        }

        public void setPromotion(String promotion) {
            this.promoNo = promotion;
        }

        public String getPromotionDescription() {
            return promotionDescription;
        }

        public void setPromotionDescription(final String promotionDescription) {
            this.promotionDescription = promotionDescription;
        }

        public String getPromotionDeactivationIndicator() {
            return promotionDeactivationIndicator;
        }

        public void setPromotionDeactivationIndicator(String promotionDeactivationIndicator) {
            this.promotionDeactivationIndicator = promotionDeactivationIndicator;
        }

        public String getTprType() {
            return tprType;
        }

        public void setTprType(final String tprType) {
            this.tprType = tprType;
        }

        public String getTprDescription() {
            return tprDescription;
        }

        public void setTprDescription(final String tprDescription) {
            this.tprDescription = tprDescription;
        }

    }

    @XStreamAlias("Price")
    public static class Price implements PriceConditionValue {

        @XStreamAlias("SellingPrice")
        private String sellingPrice;

        @XStreamAlias("ConditionPricingUnit")
        private String conditionPricingUnit;

        @XStreamAlias("CurrencyCode")
        private String currencyCode;

        @XStreamAlias("FoodsLastRetailPrice")
        private String foodsLastRetailPrice;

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

        public String getQuantity() {
            return conditionPricingUnit;
        }

        public String getFoodsLastRetailPrice() {
            return foodsLastRetailPrice;
        }

        public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
            this.foodsLastRetailPrice = foodsLastRetailPrice;
        }

        public String getCurrencyKey() {
            return currencyCode;
        }

        public String getAmount() {
            return sellingPrice;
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

        @XStreamAlias("IntegrationExtension")
        private GenericPriceMessage.IntegrationExtension integrationExtension;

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

        public GenericPriceMessage.IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final GenericPriceMessage.IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class IntegrationExtension {

        @XStreamAlias("ReceiverPartnerNum")
        private String receiverPartnerNum;

        @XStreamAlias("IDocNum")
        private String idocNum;

        public void setReceiverPartnerNum(final String receiverPartnerNum) {
            this.receiverPartnerNum = receiverPartnerNum;
        }

        public String getReceiverPartnerNum() {
            return receiverPartnerNum;
        }

        public String getIdocNum() {
            return idocNum;
        }

        public void setIdocNum(String idocNum) {
            this.idocNum = idocNum;
        }
    }

    public String getMessageId() {
        return header == null ? null : header.getMessageId();
    }

    public Instant getCreatedAt() {
        return header == null ? null : header.getCreatedAt();
    }

    public List<? extends PricedArticle> getPricedArticles() {
        return payload == null ? null : payload.getPricing().getArticles();
    }

    public String getPriceList() {
        if (header != null) {
            final GenericPriceMessage.IntegrationExtension integrationExtension = header.getIntegrationExtension();
            return integrationExtension == null ? null : integrationExtension.getReceiverPartnerNum();
        } else {
            return null;
        }
    }

    public String getIdocNumber() {
        if (header != null) {
            final GenericPriceMessage.IntegrationExtension integrationExtension = header.getIntegrationExtension();
            return integrationExtension == null ? null : integrationExtension.getIdocNum();
        } else {
            return null;
        }

    }
}
