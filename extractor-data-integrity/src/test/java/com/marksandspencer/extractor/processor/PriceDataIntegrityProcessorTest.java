package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.WholeSalePriceRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.Instant;


import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;


public class PriceDataIntegrityProcessorTest {

    private final PriceRepository priceRepository = mock(PriceRepository.class);

    private final WholeSalePriceRepository wholeSalePriceRepository = mock(WholeSalePriceRepository.class);

    DataIntegrityProcessor priceDataIntegrityProcessor = new PriceDataIntegrityProcessor(priceRepository, wholeSalePriceRepository);

    public static I0882Message priceMessage;

    public static I0882Message.MdInterface mdInterface;

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:27:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.07.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    @BeforeClass
    public static void getMessage() {

        priceMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
        mdInterface = I0882MessageCreator.getMdInterface(priceMessage, 0);

    }

    @Test
    public void testGetDataIntegrityResult() throws Exception {

        DataIntegrityResult dataIntegrityResult = priceDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
        assertEquals(0, dataIntegrityResult.getiDocCountInMongo());
        assertEquals(2, dataIntegrityResult.getiDocCountInSap());
        assertEquals(0, dataIntegrityResult.getAdditionalIDocsInMongo().size());
        assertEquals(2, dataIntegrityResult.getAdditionalIDocsInSap().size());
        assertEquals(2, dataIntegrityResult.getPriceModifiedCountInSap());
        assertEquals(1, dataIntegrityResult.getSiteNumInSap().size());
        assertEquals(2, dataIntegrityResult.getChangeIndicatorInSap().size());
        assertEquals(1, dataIntegrityResult.getUomInSap().size());
        assertEquals(2, dataIntegrityResult.getiDocNumberPerSiteInSap().size());
        assertEquals(1, dataIntegrityResult.getiDocCountPerUomPerSiteInSap().size());

    }

}
