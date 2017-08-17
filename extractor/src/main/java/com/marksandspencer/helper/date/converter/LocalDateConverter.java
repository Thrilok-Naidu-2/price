package com.marksandspencer.helper.date.converter;

import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateConverter extends AbstractSingleValueConverter {
    @Override
    public boolean canConvert(final Class type) {
        return (type != null) && type.equals(LocalDate.class);
    }

    @Override
    public String toString(final Object source) {
        return source.toString();
    }

    @Override
    public Object fromString(final String str) {
        return LocalDate.parse(str, DateTimeFormatter.BASIC_ISO_DATE);
    }
}