package com.marksandspencer.helper.date;

import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeConverter extends AbstractSingleValueConverter {
    public boolean canConvert(final Class type) {
        return (type != null) && type.equals(LocalDateTime.class);
    }

    public String toString(final Object source) {
        return source.toString();
    }

    public Object fromString(final String str) {
        return LocalDateTime.parse(str, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}