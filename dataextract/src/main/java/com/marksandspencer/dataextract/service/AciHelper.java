package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AciVariables;

import java.util.Map;

public interface AciHelper {

    AciVariables populateAciVariables(final PriceRequest priceRequest, final String statusId);

    Map<String, String> populateAciEnvironmentVariables(final PriceRequest priceRequest, final String statusId);

    AciVariables getAciVariables();

}