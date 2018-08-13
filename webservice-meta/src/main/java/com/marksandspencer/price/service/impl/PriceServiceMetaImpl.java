package com.marksandspencer.price.service.impl;


import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.domain.enums.InterfaceType;
import com.marksandspencer.price.domain.response.PriceCountResponse;
import com.marksandspencer.price.exception.NoInterfaceTypeFoundException;
import com.marksandspencer.price.helper.DateTimeExtractUtils;
import com.marksandspencer.price.repository.PriceMetaRepository;
import com.marksandspencer.price.service.PriceMetaService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
public class PriceServiceMetaImpl implements PriceMetaService {

    private final PriceMetaRepository priceMetaRepository;

    public PriceServiceMetaImpl(final PriceMetaRepository priceMetaRepository) {
        this.priceMetaRepository = priceMetaRepository;
    }

    @Override
    public PriceCountResponse getPriceCount(String interfaceType) {

        List<String> priceInterface = Arrays.asList(InterfaceType.I0020.value(), InterfaceType.I0165.value(), InterfaceType.I0036.value());

        if (!(priceInterface.contains(interfaceType))) {

            throw new NoInterfaceTypeFoundException("Invalid interface Type provided for price " + interfaceType);
        }

        return new PriceCountResponse(priceMetaRepository.countByInterfaceType(interfaceType));
    }

    @Override
    public DataIntegrityResult getPriceDataForDateRange(final String startTime, final String endTime) {
        Instant dateFrom = DateTimeExtractUtils.getInstantFromParsedDate(startTime);
        Instant dateTo = DateTimeExtractUtils.getInstantFromParsedDate(endTime);
        return priceMetaRepository.findByStartTimeAndEndTime(dateFrom, dateTo);
    }

}
