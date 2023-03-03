package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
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

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    //(second minutes hours dayofthemonth month dayoftheweek)
    @Scheduled(cron = "0 0/1 * * * *") // 24 hours format
    //@Scheduled(cron = "0 30 10 * * ?")
    public void removeDataIntegrityDocument() {
        LocalDateTime purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod);
        Instant date = purgeLimit.toInstant(ZoneOffset.UTC);

        List<DataIntegrityResult> dataIntegrityResults = dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(date);
        if (!CollectionUtils.isEmpty(dataIntegrityResults)) {
           // dataIntegrityRepository.deleteAll(dataIntegrityResults);
            logger.info("List of deleted data integrity document by scheduler: " + dataIntegrityResults);
        } else {
            logger.info("There is no document to delete for scheduler : " + dataIntegrityResults);
        }
    }

}
