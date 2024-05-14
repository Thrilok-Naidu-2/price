package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;



@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "SAP_IS"
        })

public class A11Report {

    @JsonProperty("SAP_IS")
    private SapIs  sapIs;

    public SapIs getSapIs() {
        return sapIs;
    }

    public void setSapIs(SapIs sapIs) {
        this.sapIs = sapIs;
    }
}
