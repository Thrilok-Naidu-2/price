package com.marksandspencer.price.factory;


import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.domain.enums.InterfaceType;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.List;


public class PriceMetaFactory {

    private static final String SOURCE_TRANSACTION_ID = "0000001261206907";

    public static DataIntegrityResult getDataIntegrityResult() {

        return createDataIntegrityResult(SOURCE_TRANSACTION_ID);
    }

    private static DataIntegrityResult createDataIntegrityResult(final String sourceTransactionId) {

        final DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setSourceTransactionId(sourceTransactionId);
        dataIntegrityResult.setLastUpdatedSource(getFormattedTimestamp());
        dataIntegrityResult.setInterfaceType(InterfaceType.I0020);
        dataIntegrityResult.setStartTime(getInstantForDateTime("25.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setEndTime(getInstantForDateTime("25.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
        return dataIntegrityResult;
    }

    public static List<DataIntegrityResult> createDataIntegrityResultsList() {

        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
        dataIntegrityResults.add(createDataIntegrityResult("0000001261199021"));
        dataIntegrityResults.add(createDataIntegrityResult("0000001261198599"));
        return dataIntegrityResults;

    }

    private static Instant getFormattedTimestamp() {
        return Instant.now();
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }
}
