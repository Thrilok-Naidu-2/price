package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;



@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "SAP_IS"
        })


@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
@Getter
@Setter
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
