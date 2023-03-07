package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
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
public class PriceDataReconciliationScheduler {

    @Autowired
    PriceDataIntegrityRepository priceDataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    //@Scheduled(cron = "0 0/1 * * * *") // 24 hours format
    @Scheduled(cron = "0 30 10 * * ?")
    public void removeDataReconciliationDocument() {
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<PriceReconciliationData> priceReconciliationData = priceDataIntegrityRepository.findByLastUpdatedEsLessThan(purgeLimit);
        if (!CollectionUtils.isEmpty(priceReconciliationData)) {
            priceDataIntegrityRepository.deleteAll(priceReconciliationData);
            logger.debug("List of deleted data reconciliation document by scheduler: " + priceReconciliationData);
        } else {
            logger.debug("There is no document to delete for scheduler");
        }
    }

}
