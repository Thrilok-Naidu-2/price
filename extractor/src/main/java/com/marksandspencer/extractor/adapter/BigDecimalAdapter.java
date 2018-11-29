package com.marksandspencer.extractor.adapter;


import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.math.BigDecimal;

public class BigDecimalAdapter extends TypeAdapter<BigDecimal> {
    @Override
    public void write(JsonWriter out, BigDecimal value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            String bigDecimal = " \"" + value.toString() + "\"" ;
            out.jsonValue(bigDecimal);
        }
    }

    @Override
    public BigDecimal read(JsonReader in) throws IOException {
        return null;
    }
}
