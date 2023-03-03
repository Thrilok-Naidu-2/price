package com.marksandspencer.extractor.scheduler;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PriceDataIntegritySchedulerTest {

    final List<DataIntegrityResult> dataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsListForI0020();

    private final DataIntegrityRepository dataIntegrityRepository = mock(DataIntegrityRepository.class);

    @Test
    public void shouldGetTheCountForScheduler() {

        when(dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(any())).thenReturn(dataIntegrityResultsList);

        LocalDateTime today = LocalDateTime.now(ZoneId.of("Europe/London")).minusDays(90);
        Instant date = today.toInstant(ZoneOffset.UTC);

        assertEquals(2, dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(date).size());


    }
}
