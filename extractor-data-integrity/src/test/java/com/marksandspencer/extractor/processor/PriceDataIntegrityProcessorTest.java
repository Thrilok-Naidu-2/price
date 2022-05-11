package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.extractor.repository.PriceReconRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class PriceDataIntegrityProcessorTest {

    private final PriceReconRepository priceReconRepository = mock(PriceReconRepository.class);

    private final FilteredPriceEventsRepository filteredPriceEventsRepository = mock(FilteredPriceEventsRepository.class);

    DataIntegrityProcessor priceDataIntegrityProcessor = new PriceDataIntegrityProcessor(priceReconRepository, filteredPriceEventsRepository);

    public static I0882Message priceMessage;

    public static I0882Message.MdInterface mdInterface;

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:27:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    @BeforeAll
    public static void getMessage() {

        priceMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
        mdInterface = I0882MessageCreator.getMdInterface(priceMessage, 0);

    }

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(priceDataIntegrityProcessor, "interfaceFilters", Arrays.asList("I0020", "I0165", "I0036", "I2789"));
    }


    @Test
    public void testGetDataIntegrityResult() throws Exception {

        DataIntegrityResult dataIntegrityResult = priceDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
        assertEquals(0, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(2, dataIntegrityResult.getiDocCountInSap());
        assertEquals(2, dataIntegrityResult.getMissingIdocsInEs().size());
        assertEquals(2, dataIntegrityResult.getPriceModifiedCountInSap());
        assertEquals(1, dataIntegrityResult.getSiteNumInSap().size());
        assertEquals(2, dataIntegrityResult.getChangeIndicatorInSap().size());
        assertEquals(1, dataIntegrityResult.getUomInSap().size());
    }

}
