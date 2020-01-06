package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.utils.datetime.DateUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Qualifier("RetailPrice")
public class RetailPriceParser extends GenericPriceParser {

    protected LocalDate parseDate(final String date) {
        return DateUtils.parseStringIntoLocalDate(date);
    }

    protected  String getIdocNumber(final BasePriceMessage priceMessage) {
        return priceMessage.getIdocNumber();
    }

}
