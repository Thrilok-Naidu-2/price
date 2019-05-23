package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


@Component
@Qualifier("StorePrice")
public class StorePriceParser extends GenericPriceParser {


    protected LocalDate parseDate(final String date) {
        return LocalDate.parse(date, DateTimeFormatter.ISO_DATE);
    }

    protected  String getIdocNumber(final PriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }



}
