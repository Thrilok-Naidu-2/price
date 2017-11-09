package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceInfoBuilder {
    private static String YEAR_START = "%s-01-01";

    private static String YEAR_END = "%s-12-31";

    private LocalDate validFrom;

    private LocalDate validTo = LocalDate.parse("9999-12-31");

    private BigDecimal amount = new BigDecimal("30.00");

    private String priceTypeCondition = "RETAIL";

    private String currency = "GBP";

    private int unitQty = 1;

    private String unitOfPrice = "EA";

    private boolean markdownIndicator;

    public PriceInfoBuilder validIn(final int year) {
        this.validFrom = LocalDate.parse(String.format(YEAR_START, year));
        this.validTo = LocalDate.parse(String.format(YEAR_END, year));
        return this;
    }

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

    public PriceInfo build() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setAmount(amount);
        priceInfo.setPriceTypeCondition(priceTypeCondition);
        priceInfo.setCurrency(currency);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setUnitOfPrice(unitOfPrice);
        priceInfo.setMarkdownIndicator(markdownIndicator);

        return priceInfo;
    }


}
