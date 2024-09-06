package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class PriceInfoBuilder {

    private LocalDate validFrom = PriceValues.START_OF_2018;

    private LocalDate validTo = PriceValues.VALID_TO;

    private BigDecimal amount = new BigDecimal(PriceValues.AMOUNT);

    private String averageAmount = PriceValues.AVERAGE_AMOUNT;

    private Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2018;

    private String messageId = "059e2cc936d011e78a8900001a7618f4";

    private String idocNumber = "0000001688445950";

    private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

    private static final String NOT_DEFINED = "NotDefined";

    private static final BigDecimal AMOUNT_2 = new BigDecimal("2.10");

    private PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static final String CURRENCY_EURO = "EUR";

    private int unitQty = Integer.parseInt(PriceValues.QUANTITY);

    private boolean markdownIndicator;

    private PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    private String promotion;

    private String promotionDescription = "Validate";

    private String tprType = "0001";

    private String tprDescription = "ExtraFree";

    private static String promotionDeactivationIndicator = null;

    private BigDecimal foodsLastRetailPrice;

    private static final String PROMOTION_DEFAULT = "0500033780";

    private static final BigDecimal FOODS_LAST_RETAIL_PRICE = new BigDecimal("10.00");




    public PriceInfoBuilder(final PriceInfo basePriceInfo) {
        validFrom = basePriceInfo.getValidFrom();
        validTo = basePriceInfo.getValidTo();
        lastUpdated = basePriceInfo.getReconciliationData().getLastUpdated();
        messageId = basePriceInfo.getReconciliationData().getMessageId();
        idocNumber = basePriceInfo.getReconciliationData().getIdocNumber();
        priceTypeCondition = basePriceInfo.getConditionType();
        amount = basePriceInfo.getAmount();
        unitQty = basePriceInfo.getUnitQty();
        markdownIndicator = basePriceInfo.isMarkdownIndicator();
        conditionTypeSap = basePriceInfo.getConditionTypeSap();
        promotion = basePriceInfo.getPromotion();
        promotionDescription = basePriceInfo.getPromotionDescription();
        tprType = basePriceInfo.getTprType();
        tprDescription = basePriceInfo.getTprDescription();
    }

    public PriceInfoBuilder() {

    }

    public PriceInfoBuilder validFrom(final LocalDate date) {
        this.validFrom = date;
        return this;
    }

    public PriceInfoBuilder validTo(final LocalDate date) {
        this.validTo = date;
        return this;
    }

    public PriceInfoBuilder promotionDeactivationIndicator(final String promotionDeactivationIndicator) {
        this.promotionDeactivationIndicator = promotionDeactivationIndicator;
        return this;
    }

    public PriceInfoBuilder foodsLastRetailPrice(final BigDecimal foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
        return this;
    }

    public PriceInfoBuilder validToEndOfTime() {
        return validTo(PriceValues.END_OF_TIME);
    }

    public PriceInfoBuilder lastUpdated(final Instant date) {
        this.lastUpdated = date;
        return this;
    }

    public PriceInfoBuilder messageId(final String messageId) {
        this.messageId = messageId;
        return this;
    }

    public PriceInfoBuilder idocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
        return this;
    }

    public PriceInfoBuilder amount(final BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public PriceInfoBuilder priceTypeCondition(final PriceEnums.ConditionType priceTypeCondition) {
        this.priceTypeCondition = priceTypeCondition;
        return this;
    }

    public PriceInfoBuilder unitQty(final int unitQty) {
        this.unitQty = unitQty;
        return this;
    }

    public PriceInfoBuilder markdownIndicator(final boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
        return this;
    }

    public PriceInfoBuilder conditionTypeSap(final PriceEnums.ConditionTypeSap conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
        return this;
    }

    public PriceInfoBuilder promotion(final String promotion) {
        this.promotion = promotion;
        return this;
    }

    public PriceInfoBuilder promotionDescription(final String promotionDescription) {
        this.promotionDescription = promotionDescription;
        return this;
    }

    public PriceInfoBuilder tprType(final String tprType) {
        this.tprType = tprType;
        return this;
    }

    public PriceInfoBuilder tprDescription(final String tprDescription) {
        this.tprDescription = tprDescription;
        return this;
    }

    public PriceInfoBuilder averageAmount(final String averageAmount) {
        this.averageAmount = averageAmount;
        return this;
    }


    public PriceInfoBuilder isStorePrice() {
        return priceTypeCondition(PriceEnums.ConditionType.TPR)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .messageId(PriceValues.MESSAGE_ID_STORE);
    }

    public PriceInfoBuilder isTpr() {
        return isTpr(PROMOTION_DEFAULT);
    }

    public PriceInfoBuilder isTpr(final String promotion) {
        return amount(new BigDecimal(PriceValues.AMOUNT_TPR))
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .promotion(promotion)
                .promotionDescription(promotionDescription)
                .tprType(tprType)
                .tprDescription(tprDescription);
    }

    public PriceInfoBuilder isMulticurrencyPrice() {
        return amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY));
    }

    public PriceInfo build() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setFoodsLastRetailPrice(foodsLastRetailPrice);
        //    priceInfo.setPromotionDeactivationIndicator(promotionDeactivationIndicator);
        //    priceInfo.setPromotionDescription(null);
        //    priceInfo.setTprType(PriceEnums.TprType.NOT_DEFINED);
        //    priceInfo.setTprDescription(PriceEnums.TprDescription.NOT_DEFINED);
        //    priceInfo.setAverageAmount(averageAmount);
        return priceInfo;
    }

    public PriceInfo buildForDeactivatedTpr() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setFoodsLastRetailPrice(foodsLastRetailPrice);
        priceInfo.setPromotionDeactivationIndicator(promotionDeactivationIndicator);
        //    priceInfo.setTprType(PriceEnums.TprType.NOT_DEFINED);
        //    priceInfo.setTprDescription(PriceEnums.TprDescription.NOT_DEFINED);
        //priceInfo.setAverageAmount(averageAmount);
        return priceInfo;
    }

    public PriceInfo buildForDeactivatedTpr(final String promotion) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(PriceValues.START_OF_2019);
        priceInfo.setValidTo(PriceValues.END_OF_2019);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setAmount(new BigDecimal(PriceValues.AMOUNT_TPR));
        priceInfo.setUnitQty(unitQty);
        priceInfo.setPromotion(promotion);
        return priceInfo;
    }


    public PriceInfo buildForTprWithWasPrice() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(promotionDescription);
        priceInfo.setTprType(tprType);
        priceInfo.setTprDescription(tprDescription);
        priceInfo.setFoodsLastRetailPrice(FOODS_LAST_RETAIL_PRICE);
        //priceInfo.setAverageAmount(averageAmount);
        return priceInfo;
    }

    public PriceInfo buildForStoreDeactivatedTpr(final String promotion) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(PriceValues.START_OF_2018);
        priceInfo.setValidTo(PriceValues.END_OF_TIME);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(PriceValues.MESSAGE_ID_STORE);
        reconciliationData.setLastUpdated(lastUpdated);
        //reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setAmount(new BigDecimal(PriceValues.AMOUNT_TPR));
        priceInfo.setUnitQty(unitQty);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(PriceValues.PROMOTION_DESC);
        priceInfo.setTprDescription(PriceValues.TPR_DESC);
        priceInfo.setTprType(PriceValues.TPR_TYPE);
        return priceInfo;
    }

    public PriceInfo buildForStoreDeactivatedTprWithAllFields(final String promotion) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(PriceValues.START_OF_2018);
        priceInfo.setValidTo(PriceValues.END_OF_TIME);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(PriceValues.MESSAGE_ID_STORE);
        reconciliationData.setLastUpdated(lastUpdated);
        //reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setAmount(new BigDecimal(PriceValues.AMOUNT_TPR));
        priceInfo.setUnitQty(unitQty);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(PriceValues.PROMOTION_DESC);
        priceInfo.setTprDescription(PriceValues.TPR_DESC);
        priceInfo.setTprType(PriceValues.TPR_TYPE);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setPromotionDeactivationIndicator(promotionDeactivationIndicator);
        return priceInfo;
    }

    public PriceInfo buildForTpr() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(promotionDescription);
        priceInfo.setTprType(tprType);
        priceInfo.setTprDescription(tprDescription);
        //priceInfo.setAverageAmount(averageAmount);
        return priceInfo;
    }


    public PriceInfo buildForCatchweightProduct() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setReconciliationData(reconciliationData);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setAverageAmount(averageAmount);
        //        priceInfo.setPromotionDescription(null);
        //        priceInfo.setTprType(PriceEnums.TprType.NOT_DEFINED);
        //        priceInfo.setTprDescription(PriceEnums.TprDescription.NOT_DEFINED);
        return priceInfo;
    }


    public PriceInfo buildWithMultipleCurrencies() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(null);
        priceInfo.setTprType(NOT_DEFINED);
        priceInfo.setTprDescription(NOT_DEFINED);

        return priceInfo;
    }

    public PriceInfo buildStorePriceWithMultipleCurrencies() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setMessageId(messageId);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setIdocNumber(idocNumber);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setAmount(AMOUNT_13);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setPromotionDescription(null);
        priceInfo.setTprType(NOT_DEFINED);
        priceInfo.setTprDescription(NOT_DEFINED);
        return priceInfo;
    }

    public PriceInfoBuilder isZmspPrice() {
        return amount(new BigDecimal(PriceValues.AMOUNT))
                .priceTypeCondition(PriceEnums.ConditionType.MinPrice)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.ZMSP);
    }
}
