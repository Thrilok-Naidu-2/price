package com.marksandspencer.helper.date.converter;

import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class InstantConverter extends AbstractSingleValueConverter {
    public boolean canConvert(final Class type) {
        return (type != null) && type.equals(Instant.class);
    }

    public String toString(final Object source) {
        return source.toString();
    }

    public Object fromString(final String str) {
        return LocalDateTime.parse(str, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toInstant(ZoneOffset.UTC);
    }
}