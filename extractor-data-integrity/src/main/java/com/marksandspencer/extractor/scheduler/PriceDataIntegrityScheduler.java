package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class PriceDataIntegrityScheduler {

    @Autowired
    DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    FilteredPriceEventsRepository filteredPriceEventsRepository;

    private static final String DATA_INTEGRITY_DOCUMENT_PRESENT = "List of deleted data integrity document by scheduler : ";

    private static final String FILTER_DOCUMENT_PRESENT = "List of deleted filter document by scheduler : ";

    private static final String DOCUMENT_NOT_PRESENT = "There is no document to delete for scheduler ";

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    // 24 hours format ((second minutes hours dayofthemonth month dayoftheweek))
    @Scheduled(cron = "0 30 10 * * ?")
    public void removeDataIntegrityDocument() {
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<DataIntegrityResult> dataIntegrityResults = dataIntegrityRepository.findByLastUpdatedLessThan(purgeLimit);
        if (!CollectionUtils.isEmpty(dataIntegrityResults)) {
            dataIntegrityRepository.deleteAll(dataIntegrityResults);
            logger.debug(DATA_INTEGRITY_DOCUMENT_PRESENT + dataIntegrityResults);
        } else {
            logger.debug(DOCUMENT_NOT_PRESENT);
        }

        List<FilteredPriceEvent> filteredPriceEventsList = filteredPriceEventsRepository.findByLastUpdatedEsLessThan(purgeLimit);
        if (!CollectionUtils.isEmpty(filteredPriceEventsList)) {
            filteredPriceEventsRepository.deleteAll(filteredPriceEventsList);
            logger.debug(FILTER_DOCUMENT_PRESENT + filteredPriceEventsList);
        } else {
            logger.debug(DOCUMENT_NOT_PRESENT);
        }
    }

}
