package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.domain.response.PriceCountResponse;

public interface PriceMetaService {

    PriceCountResponse getPriceCount(String interfaceType);

    /**
     * This method will return PriceData by searching with criteria.
     * @param startTime accepts date in dd-mm-yyyy, throws ParseException
     * @param endTime accepts date in dd-mm-yyyy, throws ParseException
     * */
    DataIntegrityResult getPriceDataForDateRange(String startTime, String endTime);

}
