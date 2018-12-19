package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.springframework.util.Assert.notNull;

public class DataExtractTimeUtils {

    @Value("${processing.parallelPriceExtract.maximumDays}")
    private long maximumDays;

    private static long maximumDaysForEffectiveFrom;

    @PostConstruct
    public void init() {
        maximumDaysForEffectiveFrom = maximumDays;
    }

    private final ParallelExtractProcessingConfig processingConfig;

    public DataExtractTimeUtils(final ParallelExtractProcessingConfig processingConfig) {
        this.processingConfig = processingConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(processingConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(DataExtractStatus dataExtractStatus, String nameExtract) {
        if (dataExtractStatus.getExtractTime() == null) {
            return null;
        }

        int expiryTime = processingConfig.getExtractIntervalMap().containsKey(nameExtract) ? processingConfig.getExtractIntervalMap().get(nameExtract) : processingConfig.getExtractInterval();

        System.out.println("**********Expiry Time *********** : " + expiryTime);

        return dataExtractStatus.getExtractTime().plus(expiryTime, ChronoUnit.HOURS);
    }

    public boolean hasExpired(DataExtractStatus dataExtractStatus, String nameExtract) {
        notNull(dataExtractStatus.getExtractTime());

        Instant currentTime = getCurrentTime();

        int expiryTime = processingConfig.getExtractIntervalMap().containsKey(nameExtract) ? processingConfig.getExtractIntervalMap().get(nameExtract) : processingConfig.getExtractInterval();

        System.out.println("**********Expiry Time *********** : " + expiryTime);

        return ChronoUnit.HOURS.between(dataExtractStatus.getExtractTime(), currentTime) >=  expiryTime;
    }

    public static boolean isValidDate(final String sinceUpdatedRegex) {
        if (isEmpty(sinceUpdatedRegex)) {
            return false;
        }
        try {
            DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(sinceUpdatedRegex);
        } catch (DateTimeParseException dateTimeException) {
            return false;
        }
        return true;
    }

    public static boolean isValidDateValue(final String sinceUpdatedRegex) {
        if (isEmpty(sinceUpdatedRegex)) {
            return false;
        }
        try {
            DateTimeFormatter.ISO_DATE.parse(sinceUpdatedRegex);
        } catch (DateTimeParseException dateTimeException) {
            return false;
        }
        return true;
    }

    public static boolean isValidStartDateRange(final String startDate, final String endDate) {
        LocalDate localStartDate = LocalDate.parse(startDate);
        LocalDate localEndDate = LocalDate.parse(endDate);
        final boolean isStartDateBeforeEndDate = !localStartDate.isAfter(localEndDate);
        final long daysBetweenDates = ChronoUnit.DAYS.between(localStartDate, localEndDate);
        return isStartDateBeforeEndDate && daysBetweenDates <= maximumDaysForEffectiveFrom;
    }
}
