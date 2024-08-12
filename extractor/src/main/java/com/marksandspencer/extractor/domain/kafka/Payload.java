
package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;


public class Payload {

    @JsonProperty("price")
    @NotNull
    private Price price;

    public Price getPrice() {
        return price;
    }

    public void setPrice(final Price price) {
        this.price = price;
    }

    public static class Price {
        @JsonProperty("productId")
        @JsonPropertyDescription("Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I2789 payload/price/productId")
        @NotNull
        private String productId;

        @JsonProperty("level")
        @JsonPropertyDescription("Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I2789 payload/price/level")
        @NotNull
        private PriceEnums.Level level;

        @JsonProperty("nodeID")
        @JsonPropertyDescription("Location where the price is active - store/website, PriceList or Sales Org.This is based on the field I2789 payload/price/nodeId")
        @Size(max = 13)
        @NotNull
        private String nodeId;

        @JsonProperty("priceByCurrency")
        @NotNull
        private List<PriceByCurrency> priceByCurrency;

        @JsonProperty("UPC")
        @JsonPropertyDescription("This is the legacy UPC id used as the unique key for the product in legacy application (introduced as cloud strategy has change to lift and shift, rather than refactor). Mapping I2789 payload/price/UPC")
        @Size(min = 8, max = 8)
        private String upc;

        @JsonProperty("baseTradeItemFormat")
        @JsonPropertyDescription("Only L, EA or KGM allowed. Defines the base units of the product. Mapping  I2789 payload/price/baseTradeItemFormat. Required to calculate current price")
        @NotNull
        private PriceEnums.UnitOfPrice baseTradeItemFormat;

        @JsonProperty("catchweightType")
        @JsonPropertyDescription("Defines the type of catchweight. Mapped from I2789/catchweightType. CW = Catchweight, LI = LooseItem, LW = LooseWeighed, SL = Sliced")
        @NotNull
        private PriceEnums.CatchweightFromSap catchweightType;


        @JsonProperty("assortListType")
        @JsonPropertyDescription("Article category of product. Mapping of I2789 payload/price/assortListType")
        @NotNull
        private PriceEnums.AssortListType assortListType;


        public PriceEnums.UnitOfPrice getBaseTradeItemFormat() {
            return baseTradeItemFormat;
        }

        public void setBaseTradeItemFormat(PriceEnums.UnitOfPrice baseTradeItemFormat) {
            this.baseTradeItemFormat = baseTradeItemFormat;
        }

        public PriceEnums.CatchweightFromSap getCatchweightType() {
            return catchweightType;
        }

        public void setCatchweightType(final PriceEnums.CatchweightFromSap catchweightType) {
            this.catchweightType = catchweightType;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public PriceEnums.Level getLevel() {
            return level;
        }

        public void setLevel(PriceEnums.Level level) {
            this.level = level;
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public List<PriceByCurrency> getPriceByCurrency() {
            return priceByCurrency;
        }

        public void setPriceByCurrency(final List<PriceByCurrency> priceByCurrency) {
            this.priceByCurrency = priceByCurrency;
        }

        public String getUpc() {
            return upc;
        }

        public void setUpc(String upc) {
            this.upc = upc;
        }

        public PriceEnums.AssortListType getAssortListType() {
            return assortListType;
        }

        public void setAssortListType(PriceEnums.AssortListType assortListType) {
            this.assortListType = assortListType;
        }
    }

    public static class PriceByCurrency {

        @JsonProperty("currency")
        @JsonPropertyDescription("ISO currency definitions 3 digit. This is taken from the I2789 payload/price/priceByCurrency/currency")
        @Size(max = 3)
        @NotNull
        public String currency;

        @JsonProperty("priceInfo")
        @JsonPropertyDescription("Used to define price status, value in given currency for retail, wholesale and selling price. There can be multiple conditionTypes and dates for a record - e.g. VKP0 and VKA0, price."
                + "This is taken from the I2789 payload/price/priceByCurrency/priceInfoList The UoM of the records to be considered is defined by where the productID in the product service cache defines catchweightType = Catchweight' then KGM, else I2789 payload/price/baseTradeItemFormat. "
                + "This derived UoM value is used to select the records in case multiple UoMs are present")
        @NotNull
        public PriceInfo priceInfo;

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(final String currency) {
            this.currency = currency;
        }

        public PriceInfo getPriceInfo() {
            return priceInfo;
        }

        public void setPriceInfo(final PriceInfo priceInfo) {
            this.priceInfo = priceInfo;
        }
    }

    public static class PriceInfo {

        @JsonProperty("validFrom")
        @JsonPropertyDescription("This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/ValidFrom")
        @NotNull
        private String validFrom;

        @JsonProperty("validTo")
        @JsonPropertyDescription("This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/ValidTo")
        @NotNull
        private String validTo;

        @JsonProperty("unitOfPrice")
        @JsonPropertyDescription("This is the units in which the item is priced in. If where the productID in the product service cache defines catchweightType = Catchweight' then KGM, else I2789 payload/price/baseTradeItemFormat")
        @NotNull
        private PriceEnums.UnitOfPrice unitOfPrice;

        @JsonProperty("amount")
        @JsonPropertyDescription("Monetary amount based on PriceUnit. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/amount for the currency")
        @Size(max = 12)
        @NotNull
        private String amount;

        @JsonProperty("unitQty")
        @JsonPropertyDescription("This is the quantity of price units that the price is associated with i.e. price per 1 KG, price per 10 eaches. Used in promotions more than retail prices. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/unitQty for the currency")
        @Size(max = 5)
        @NotNull
        private String unitQty;

        @JsonProperty("averageAmount")
        @JsonPropertyDescription("Only populated for a catchweight product (where the productID in the product service cache defines catchweightType = Catchweight) and where unitOfPrice = KGM. Mapped by I2789 payload/price/priceByCurrency/priceInfoList/averageAmount")
        private String averageAmount;

        @JsonProperty("markdownIndicator")
        @JsonPropertyDescription("Defines whether this is a markdown price used in clearance sales. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/markdownIndicator. True implies the price is a markdown")
        @NotNull
        private Boolean markdownIndicator;

        @JsonProperty("promotion")
        @JsonPropertyDescription("ID of a promotion being used to set the price (only for TPRs) and hence remove any TPR records that are ophaned after a date change. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/promotion")
        private String promotion;


        @JsonProperty("tprType")
        @JsonPropertyDescription("Alphanumeric code. Defines type of offer for a temporary price reduction (TPR). Mapped by I2789 payload/price/priceByCurrency/priceInfoList/tprType")
        private String tprType;

        @JsonProperty("tprDescription")
        @JsonPropertyDescription("Name of TPR Type. 0001 = Extra Free, 0002 = Genuine TPR, 0003 = Fixed Price , 0004 = Reduced to Clear. Mapped by I2789 payload/price/priceByCurrency/priceInfoList/tprDescription")
        private String tprDescription;

        @JsonProperty("promotionDescription")
        @JsonPropertyDescription("Text description of the TPR offer e.g. Buy 2 for £1. Mapped by I2789 payload/price/priceByCurrency/priceInfoList/promotionDescription")
        private String promotionDescription;

        @JsonProperty("promotionDeactivationIndicator")
        @JsonPropertyDescription("Indicates if a promotion is deactivated . Mapped from I0020 AssortmentList/UoM/UoMCondition/Promotion or I0165 Pricing/Article/UOM/Promotion/PromotionDeactivationIndicator")
        private String promotionDeactivationIndicator;

        @JsonProperty("foodsLastRetailPrice")
        @JsonPropertyDescription("Monetary amount based on Retail PreviousPrice. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/foodsLastRetailPrice for the currency")
        @Size(max = 12)
        private String foodsLastRetailPrice;


        @JsonProperty("conditionType")
        @JsonPropertyDescription("Price condition type - Retail, TPR. This is taken from the I2789 payload/price/priceByCurrency/priceInfoList/conditionType")
        @NotNull
        private PriceEnums.ConditionType conditionType;

        public String getValidFrom() {
            return validFrom;
        }

        public void setValidFrom(String validFrom) {
            this.validFrom = validFrom;
        }

        public String getValidTo() {
            return validTo;
        }

        public void setValidTo(String validTo) {
            this.validTo = validTo;
        }

        public PriceEnums.UnitOfPrice getUnitOfPrice() {
            return unitOfPrice;
        }

        public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
            this.unitOfPrice = unitOfPrice;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getUnitQty() {
            return unitQty;
        }

        public void setUnitQty(String unitQty) {
            this.unitQty = unitQty;
        }

        public String getAverageAmount() {
            return averageAmount;
        }

        public void setAverageAmount(String averageAmount) {
            this.averageAmount = averageAmount;
        }

        public Boolean getMarkdownIndicator() {
            return markdownIndicator;
        }

        public void setMarkdownIndicator(Boolean markdownIndicator) {
            this.markdownIndicator = markdownIndicator;
        }

        public String getPromotion() {
            return promotion;
        }

        public void setPromotion(String promotion) {
            this.promotion = promotion;
        }

        public String getTprType() {
            return tprType;
        }

        public void setTprType(String tprType) {
            this.tprType = tprType;
        }

        public String getTprDescription() {
            return tprDescription;
        }

        public void setTprDescription(String tprDescription) {
            this.tprDescription = tprDescription;
        }

        public String getPromotionDescription() {
            return promotionDescription;
        }

        public void setPromotionDescription(String promotionDescription) {
            this.promotionDescription = promotionDescription;
        }

        public String getPromotionDeactivationIndicator() {
            return promotionDeactivationIndicator;
        }

        public void setPromotionDeactivationIndicator(String promotionDeactivationIndicator) {
            this.promotionDeactivationIndicator = promotionDeactivationIndicator;
        }

        public String getFoodsLastRetailPrice() {
            return foodsLastRetailPrice;
        }

        public void setFoodsLastRetailPrice(final String foodsLastRetailPrice) {
            this.foodsLastRetailPrice = foodsLastRetailPrice;
        }

        public PriceEnums.ConditionType getConditionType() {
            return conditionType;
        }

        public void setConditionType(PriceEnums.ConditionType conditionType) {
            this.conditionType = conditionType;
        }
    }
}

