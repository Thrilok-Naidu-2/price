package com.marksandspencer.price.domain.mapper.objects.current;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "nodeId",
        "sapSiteCode",
        "foodsLastRetailPrice",
        "date",
        "priceByCurrency",
        "unitOfPrice",
        "promotion",
        "markdownIndicator"
        })
@ApiModel(description = "Current Price")
public class  Price {

    @JsonProperty
    @Id
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I0020 AssortmentList/ArticleNo or I0165 Pricing/ArticleNo")
    private String productId;

    @JsonProperty
    @Schema(description = "Defines whether the article is Foods, ClothingAndHome or both. Used to filter. Mapping of I0020 Payload/AssortmentList/AssortListType. A = ClothingAndHome, B=Food, C=Outlet")
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @Schema(description = "Node within the level (Location) where the price is active - store/website, PriceList or Sales Org. Assumptions: node IDs across GLNs, Sales orgs and price lists are unique - i.e GLNs 13 char, sales org 4 char, price list max 3 char.")
    private String nodeId;

    @JsonProperty
    @Schema(description = "legacy site ID from SAP for applications not able to build GLN. Enables applications to request store prices using sapSiteCodes. Mapping of I0165 Pricing/SiteNo")
    private String sapSiteCode;

    @JsonProperty
    @Field(value = "foodsLastRetailPrice")
    @Schema(description = "Only set if the conditionType is TPR. Monetary amount based on Retail PreviousPrice. This is taken from the I2789 payload/price/priceByCurrency/priceInfo/foodsLastRetailPrice for the currency")
    private String foodsLastRetailPrice;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "date")
    @Schema(description = "start date for which the price applies YYYY-MM-DD")
    private LocalDate date;

    @JsonProperty
    private List<com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency> priceByCurrency;

    @JsonProperty
    @Field(value = "unitOfPrice")
    @Schema(description = "This is the units in which the item is priced in.  If where the productID in the product service cache defines catchweightType = Catchweight' then KGM, else I0020 AssortmentList/BaseUoM or I0165 Pricing/Article/BaseUOM")
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    @Schema(description = "ID of a promotion if the current price is set by a promotional TPR. This is taken from the I0020 AssortmentList/UoM/UoMCondition/Promotion")
    private String promotion;

    @JsonProperty
    @Schema(description = "Defines whether this is a markdown price used in clearance sales. This is taken from the I0020 AssortmentList/UoM/UoMCondition/MarkDownInd, where UoM refers to the values used in unitOfPrice")
    private Boolean markdownIndicator;

    @JsonProperty
    @Schema(description = "Text description of the TPR offer e.g. Buy 2 for £1. Mapped by I0020 payload/price/priceByCurrency/priceInfoList/promotionDescription")
    private String promotionDescription;

    @JsonProperty
    @Schema(description = "Alphanumeric code. Defines type of offer for a temporary price reduction .Sample values such as 0001 , 0002 , 0003 (TPR). Mapped by I0020 payload/price/priceByCurrency/priceInfoList/tprType")
    private String tprType;

    @JsonProperty
    @Schema(description = "Name of TPR Type. 0001 = Extra Free, 0002 = Genuine TPR, 0003 = Fixed Price , 0004 = Reduced to Clear. Mapped by I0020 payload/price/priceByCurrency/priceInfoList/tprDescription")
    private String tprDescription;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public String getNodeId() {
        return nodeId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency> getPriceByCurrency() {
        return priceByCurrency;
    }

    public void setPriceByCurrency(List<com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency> priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public String getPromotion() {
        return promotion;
    }

    public void setPromotion(String promotion) {
        this.promotion = promotion;
    }

    public Boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(Boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    public String getPromotionDescription() {
        return promotionDescription;
    }

    public void setPromotionDescription(String promotionDescription) {
        this.promotionDescription = promotionDescription;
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

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Price price = (Price) o;

        return new EqualsBuilder()
                .append(markdownIndicator, price.markdownIndicator)
                .append(productId, price.productId)
                .append(assortmentListType, price.assortmentListType)
                .append(nodeId, price.nodeId)
                .append(sapSiteCode, price.sapSiteCode)
                .append(foodsLastRetailPrice, price.foodsLastRetailPrice)
                .append(date, price.date)
                .append(priceByCurrency, price.priceByCurrency)
                .append(unitOfPrice, price.unitOfPrice)
                .append(promotion, price.promotion)
                .append(promotionDescription, price.promotionDescription)
                .append(tprType, price.tprType)
                .append(tprDescription, price.tprDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(assortmentListType)
                .append(nodeId)
                .append(sapSiteCode)
                .append(foodsLastRetailPrice)
                .append(date)
                .append(priceByCurrency)
                .append(unitOfPrice)
                .append(promotion)
                .append(markdownIndicator)
                .append(promotionDescription)
                .append(tprType)
                .append(tprDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("assortmentListType", assortmentListType)
                .append("nodeId", nodeId)
                .append("sapSiteCode", sapSiteCode)
                .append("foodsLastRetailPrice", foodsLastRetailPrice)
                .append("date", date)
                .append("priceByCurrency", priceByCurrency)
                .append("unitOfPrice", unitOfPrice)
                .append("promotion", promotion)
                .append("markdownIndicator", markdownIndicator)
                .append("promotionDescription", promotionDescription)
                .append("tprType", tprType)
                .append("tprDescription", tprDescription)
                .toString();
    }
}
