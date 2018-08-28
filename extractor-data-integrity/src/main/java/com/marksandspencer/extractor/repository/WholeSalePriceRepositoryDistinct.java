package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;

import java.time.Instant;
import java.util.List;

public interface WholeSalePriceRepositoryDistinct {
    List<PriceQueryResultSet> findIntegrityDataBetweenDates(Instant dateFrom, Instant dateTo);
}
