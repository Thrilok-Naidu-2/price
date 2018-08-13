package com.marksandspencer.price.helper;

import com.marksandspencer.price.exception.ValidationException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;

import static org.apache.commons.lang3.StringUtils.isEmpty;

public class DateTimeExtractUtils {

    public static Instant getInstantFromParsedDate(final String sinceUpdatedRegex) throws ValidationException {
        if (isEmpty(sinceUpdatedRegex)) {
            return null;
        }
        try {
            TemporalAccessor temporalAccessor = DateTimeFormatter.ISO_DATE.parse(sinceUpdatedRegex);
            LocalDate localDate = LocalDate.from(temporalAccessor);
            return localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException dateException) {
            try {
                TemporalAccessor temporalAccessor = DateTimeFormatter.ISO_DATE_TIME.parse(sinceUpdatedRegex);
                LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
                return localDateTime.toInstant(ZoneOffset.UTC);
            } catch (DateTimeParseException dateTimeException) {
                throw new ValidationException(sinceUpdatedRegex + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].");
            }
        }
    }
}
