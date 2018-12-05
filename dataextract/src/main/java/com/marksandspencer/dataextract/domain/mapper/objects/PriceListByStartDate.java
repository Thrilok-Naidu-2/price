package com.marksandspencer.dataextract.domain.mapper.objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;

/**
 * Created by 1462681 on 11/26/2018.
 */
public class PriceListByStartDate {

    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private PriceEnums.Level level;

    @JsonProperty
    private String nodeId;

    @JsonProperty
    private String currency;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validTo;

    @JsonProperty
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    private String amount;



}
