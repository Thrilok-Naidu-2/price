package com.marksandspencer.extractor.adapter;


import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class LocalDateAdapter extends TypeAdapter<LocalDate> {
    @Override
    public void write(JsonWriter out, LocalDate value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        } else {
            final Instant instant = value.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
            String mongo = "{" + " \"" + "$date" + "\"" + " : " + " \"" + instant.toString() + "\"" + "}";
            out.jsonValue(mongo);
        }
    }

    @Override
    public LocalDate read(JsonReader in) throws IOException {
        return null;
    }
}
