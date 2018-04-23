package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class PriceInfoBuilder {

    private LocalDate validFrom = PriceValues.START_OF_2018;

    private LocalDate validTo = PriceValues.VALID_TO;

    private BigDecimal amount = new BigDecimal(PriceValues.AMOUNT);

    private Instant lastUpdated = PriceValues.CREATED_TIMESTAMP_START_OF_2018;

    private String messageId = "059e2cc936d011e78a8900001a7618f4";

    private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

    private static final BigDecimal AMOUNT_2 = new BigDecimal("2.10");

    private PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static final String CURRENCY_EURO = "EUR";

    private int unitQty = Integer.parseInt(PriceValues.QUANTITY);

    private boolean markdownIndicator;

    private PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    public PriceInfoBuilder validFrom(final LocalDate date) {
        this.validFrom = date;
        return this;
    }

    public PriceInfoBuilder validTo(final LocalDate date) {
        this.validTo = date;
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

    public PriceInfoBuilder conditionTypeSap(final PriceEnums.ConditionTypeSap  conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
        return this;
    }

    public PriceInfoBuilder isStorePrice() {
        return priceTypeCondition(PriceEnums.ConditionType.TPR)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0)
                .messageId(PriceValues.MESSAGE_ID_STORE);
    }

    public PriceInfoBuilder isMarkdownPrice() {
        return amount(new BigDecimal(PriceValues.AMOUNT_MARKDOWN))
                .priceTypeCondition(PriceEnums.ConditionType.TPR)
                .conditionTypeSap(PriceEnums.ConditionTypeSap.VKA0);
    }

    public PriceInfoBuilder isMulticurrencyPrice() {
        return amount(new BigDecimal(PriceValues.AMOUNT_MULTICURRENCY));
    }

    public PriceInfo build() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setMessageId(messageId);
        priceInfo.setLastUpdated(lastUpdated);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        return priceInfo;
    }

    public PriceInfo buildWithMultipleCurrencies() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setMessageId(messageId);
        priceInfo.setLastUpdated(lastUpdated);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
//        final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
//        priceByCurrency2.setAmount(AMOUNT_13);
//        priceByCurrency2.setUnitQty(unitQty);
//        priceByCurrency2.setCurrency(CURRENCY_EURO);
//        priceByCurrencyList.add(priceByCurrency2);
        priceInfo.setConditionTypeSap(conditionTypeSap);

        return priceInfo;
    }

    public PriceInfo buildStorePriceWithMultipleCurrencies() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setMessageId(messageId);
        priceInfo.setLastUpdated(lastUpdated);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setMarkdownIndicator(markdownIndicator);
//        final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
//        priceByCurrency1.setAmount(AMOUNT_2);
//        priceByCurrency1.setUnitQty(unitQty);
//        priceByCurrency1.setCurrency(CURRENCY_EURO);
//        priceByCurrencyList.add(priceByCurrency1);
        priceInfo.setAmount(AMOUNT_13);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setConditionTypeSap(conditionTypeSap);

        return priceInfo;
    }
}
