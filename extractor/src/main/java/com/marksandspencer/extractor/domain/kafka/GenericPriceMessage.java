package com.marksandspencer.extractor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class GenericPriceMessage implements PriceMessage {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    @XStreamAlias("AssortmentList")
    public static class AssortmentList implements PricedArticle {

        @XStreamAlias("SiteNo")
        private String siteNo;

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("AssortListType")
        private String assortmentListType;

        @XStreamImplicit
        private List<Uom> uoms;

        @XStreamAlias("BaseUoM")
        private String baseUom;

        @XStreamAlias("AssortListChangeInd")
        private String assortmentListChangeIndicator;

        @XStreamAlias("UnitTypeCode")
        private String unitTypeCode;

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

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(String assortmentListType) {
            this.assortmentListType = assortmentListType;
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
        private String uom;

        @XStreamAlias("BUoMConvNumerator")
        private String uomConvNumerator;

        @XStreamAlias("BUoMConvDenominator")
        private String uomConvDenominator;

        @XStreamImplicit
        private List<Condition> conditions;

        public String getUom() {
            return uom;
        }

        public void setUom(final String uom) {
            this.uom = uom;
        }

        public String getUomConvNumerator() {
            return uomConvNumerator;
        }

        public void setUomConvNumerator(final String uomConvNumerator) {
            this.uomConvNumerator = uomConvNumerator;
        }

        public String getUomConvDenominator() {
            return uomConvDenominator;
        }

        public void setUomConvDenominator(final String uomConvDenominator) {
            this.uomConvDenominator = uomConvDenominator;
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
        private String conditionType;

        @XStreamAlias("ValidFromDate")
        private String validFromDate;

        @XStreamAlias("ValidToDate")
        private String validToDate;

        @XStreamImplicit
        private List<ConditionValue> conditionValues;

        @XStreamAlias("MarkDownInd")
        private String markdownIndicator;

        @XStreamAlias("Promotion")
        private String promotion;

        @XStreamAlias("PromotionDescription")
        private String promotionDescription;

        @XStreamAlias("PromotionDeactivationIndicator")
        private String promotionDeactivationIndicator;

        @XStreamAlias("TPRTypeDescription")
        private String tprDescription;

        @XStreamAlias("TPRTypeCode")
        private String tprType;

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

        public String getPromotion() {
            return promotion;
        }

        public void setPromotion(String promotion) {
            this.promotion = promotion;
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

        //        public String getPromotionDescription() {
//            return null;
//        }
//
//        public String getTprType() {
//            return PriceEnums.TprType.NOT_DEFINED.value();
//        }
//
//        public String getTprDescription() {
//            return PriceEnums.TprDescription.NOT_DEFINED.value();
//        }

    }

    @XStreamAlias("UoMConditionValue")
    public static class ConditionValue implements PriceConditionValue {

        @XStreamAlias("Amount")
        private String amount;

        @XStreamAlias("CurrencyKey")
        private String currencyKey;

        @XStreamAlias("Quantity")
        private String quantity;

        @XStreamAlias("FoodsLastRetailPrice")
        private String foodsLastRetailPrice;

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

        public String getFoodsLastRetailPrice() {
            return foodsLastRetailPrice;
        }

        public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
            this.foodsLastRetailPrice = foodsLastRetailPrice;
        }
    }

    public static class Payload {

        @XStreamImplicit
        private List<AssortmentList> assortmentList;

        public List<AssortmentList> getAssortmentList() {
            return assortmentList;
        }

        public void setAssortmentList(final List<AssortmentList> assortmentList) {
            this.assortmentList = assortmentList;
        }

    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private Instant createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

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

        public IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class IntegrationExtension {

		@XStreamAlias("IDocNum")
		private String idocNum;

		@XStreamAlias("ReceiverPartnerNum")
		private String receiverPartnerNum;

		public String getIdocNum() {
			return idocNum;
		}

		public void setIdocNum(final String idocNum) {
			this.idocNum = idocNum;
		}

		public void setReceiverPartnerNum(final String receiverPartnerNum) {
			this.receiverPartnerNum = receiverPartnerNum;
		}

		public String getReceiverPartnerNum() {
			return receiverPartnerNum;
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

	public String getPriceList() {
		if (header != null) {
			final IntegrationExtension integrationExtension = header.getIntegrationExtension();
			return integrationExtension == null ? null : integrationExtension.getReceiverPartnerNum();
		} else {
			return null;
		}
	}

	public String getIdocNumber() {
		if (header != null) {
			final IntegrationExtension integrationExtension = header.getIntegrationExtension();
			return integrationExtension == null ? null : integrationExtension.getIdocNum();
		} else {
			return null;
		}

	}


}