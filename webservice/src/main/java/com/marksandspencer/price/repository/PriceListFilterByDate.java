package com.marksandspencer.price.repository;


import com.marksandspencer.price.domain.PriceListingResponse;

import java.time.LocalDate;
import java.util.List;
import com.marksandspencer.price.domain.newtask.NewPrice;
import org.springframework.data.repository.PagingAndSortingRepository;


public interface PriceListFilterByDate {


    public List<PriceListingResponse> findBynodeIdInAndStartDate(final String nodeId, final LocalDate startDate) ;


}




