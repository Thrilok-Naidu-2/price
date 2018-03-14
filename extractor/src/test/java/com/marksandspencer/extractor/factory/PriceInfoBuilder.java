package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class PriceInfoBuilder {

    private LocalDate validFrom;

    private LocalDate validTo = LocalDate.parse("9999-12-31");

    private Instant lastUpdated;

    private String messageId;

    private BigDecimal amount = new BigDecimal("30.00");

    private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

    private static final BigDecimal AMOUNT_2 = new BigDecimal("2.10");


    private static final Instant LAST_UPDATED_TIMESTAMP = InstantUtils.fromIsoDateTime("2017-05-12T07:01:13");


    private PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private String currency = "GBP";

    private static final String CURRENCY_EURO = "EUR";

    private int unitQty = 1;

    private PriceEnums.UnitOfPrice unitOfPrice = PriceEnums.UnitOfPrice.EA;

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

    public PriceInfoBuilder currency(final String currency) {
        this.currency = currency;
        return this;
    }

    public PriceInfoBuilder unitQty(final int unitQty) {
        this.unitQty = unitQty;
        return this;
    }

    public PriceInfoBuilder unitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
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

    public PriceInfo build() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setMessageId(messageId);
        priceInfo.setLastUpdated(lastUpdated);
        priceInfo.setConditionType(priceTypeCondition);

        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setAmount(amount);
        priceByCurrency.setUnitQty(unitQty);
        priceByCurrency.setCurrency(currency);
        priceByCurrencyList.add(priceByCurrency);
        priceInfo.setPriceByCurrencyList(priceByCurrencyList);
        priceInfo.setUnitOfPrice(unitOfPrice);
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
        priceInfo.setUnitOfPrice(unitOfPrice);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
        final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
        priceByCurrency1.setAmount(amount);
        priceByCurrency1.setUnitQty(unitQty);
        priceByCurrency1.setCurrency(currency);
        priceByCurrencyList.add(priceByCurrency1);
//        final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
//        priceByCurrency2.setAmount(AMOUNT_13);
//        priceByCurrency2.setUnitQty(unitQty);
//        priceByCurrency2.setCurrency(CURRENCY_EURO);
//        priceByCurrencyList.add(priceByCurrency2);
        priceInfo.setPriceByCurrencyList(priceByCurrencyList);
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
        priceInfo.setUnitOfPrice(unitOfPrice);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
//        final PriceByCurrency priceByCurrency1 = new PriceByCurrency();
//        priceByCurrency1.setAmount(AMOUNT_2);
//        priceByCurrency1.setUnitQty(unitQty);
//        priceByCurrency1.setCurrency(CURRENCY_EURO);
//        priceByCurrencyList.add(priceByCurrency1);
        final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
        priceByCurrency2.setAmount(AMOUNT_13);
        priceByCurrency2.setUnitQty(unitQty);
        priceByCurrency2.setCurrency(currency);
        priceByCurrencyList.add(priceByCurrency2);
        priceInfo.setPriceByCurrencyList(priceByCurrencyList);
        priceInfo.setConditionTypeSap(conditionTypeSap);

        return priceInfo;
    }
}
