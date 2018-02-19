package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PriceInfoBuilder {

    private LocalDate validFrom;

    private LocalDate validTo = LocalDate.parse("9999-12-31");

    private BigDecimal amount = new BigDecimal("30.00");

    private static final BigDecimal AMOUNT_13 = new BigDecimal("13.00");

    private static final BigDecimal AMOUNT_14 = new BigDecimal("14.00");

    private String priceTypeCondition = "RETAIL";

    private String currency = "GBP";

    private static final String CURRENCY_EURO = "EUR";

    private int unitQty = 1;

    private String unitOfPrice = "EA";

    private boolean markdownIndicator;

    public PriceInfoBuilder validFrom(final LocalDate date) {
        this.validFrom = date;
        return this;
    }

    public PriceInfoBuilder validTo(final LocalDate date) {
        this.validTo = date;
        return this;
    }

    public PriceInfoBuilder amount(final BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public PriceInfoBuilder priceTypeCondition(final String priceTypeCondition) {
        this.priceTypeCondition = priceTypeCondition;
        return this;
    }

    public PriceInfoBuilder currency(final String currency) {
        this.currency = currency;
        return this;
    }

    public PriceInfo build() {
        return buildPriceInfo(buildPriceByCurrency());
    }

    public PriceInfo buildWithMultipleCurrencies() {
        return buildPriceInfo(buildMultiplePriceByCurrency());
    }

    private PriceInfo buildPriceInfo(List<PriceByCurrency> priceByCurrencyList) {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setPriceTypeCondition(priceTypeCondition);
        priceInfo.setPriceByCurrencyList(buildPriceByCurrency());
        priceInfo.setPriceByCurrencyList(priceByCurrencyList);
        priceInfo.setUnitOfPrice(unitOfPrice);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        return priceInfo;
    }

    private List<PriceByCurrency> buildPriceByCurrency() {
        final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setAmount(amount);
        priceByCurrency.setUnitQty(unitQty);
        priceByCurrency.setCurrency(currency);
        priceByCurrencyList.add(priceByCurrency);
        return priceByCurrencyList;
    }

    public List<PriceByCurrency> buildMultiplePriceByCurrency() {
        final List<PriceByCurrency> priceByCurrencyList = buildPriceByCurrency();
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setAmount(AMOUNT_13);
        priceByCurrency.setUnitQty(unitQty);
        priceByCurrency.setCurrency(CURRENCY_EURO);
        priceByCurrencyList.add(priceByCurrency);
        return priceByCurrencyList;
    }

}
