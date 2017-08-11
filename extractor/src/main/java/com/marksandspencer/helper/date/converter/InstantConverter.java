package com.marksandspencer.helper.date.converter;

import com.marksandspencer.utils.time.InstantUtils;
import com.thoughtworks.xstream.converters.basic.AbstractSingleValueConverter;

import java.time.Instant;

public class InstantConverter extends AbstractSingleValueConverter {
    @Override
    public boolean canConvert(final Class type) {
        return (type != null) && type.equals(Instant.class);
    }

    @Override
    public String toString(final Object source) {
        return source.toString();
    }

    @Override
    public Object fromString(final String str) {
        return InstantUtils.fromIsoDateTime(str);
    }
}