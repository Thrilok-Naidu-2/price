package com.marksandspencer.extractor.processor;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.utils.A11ReportMessageCreator;
import com.marksandspencer.extractor.utils.PriceMessageCreator;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import java.io.IOException;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class TprDeletionProcessorTest {

    @Mock
    protected PriceRepository priceRepository;

    @Mock
    protected CacheLoader cacheLoader;

    @Mock
    protected PriceEventProcessor priceEventProcessor;

    @InjectMocks
    protected TprDeletionProcessor tprDeletionProcessor;

    @Test
    @DisplayName("Test case to verify TprDeletionProcessor.deleteTprForStoreLevelPrice is working as expected")
    public void testProcess() throws IOException, ProcessingException {
        Logger testLogger = (Logger) LoggerFactory.getLogger(TprDeletionProcessor.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        testLogger.addAppender(listAppender);

        final A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsg();
        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(false)));
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(PriceMessageCreator.createBareMinimumGlnToSapSiteCodeData());
        tprDeletionProcessor.deleteTprForStoreLevelPrice(a11ReportMsg);
        verify(priceRepository, times(2)).findByProductId(any(String.class));
        verify(priceRepository, times(2)).save(any(Price.class));
        verify(priceEventProcessor, times(2)).publishEvent(any(String.class));
        Optional<Price> updatedPrice = priceRepository.findByProductId("000000000060109377");
        assertEquals("5012068014535", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertNotEquals("0500039905", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertNotEquals("0500032993", updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());

        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("TPR Segment for Article 000000000060109377 with nodeId 1184 and PromotionId 0500039905 has been deleted in the VKAO's and MergedPriceList", logsList.get(0).getFormattedMessage());
        assertEquals(Level.INFO, logsList.get(0).getLevel());
        assertEquals("The ProductId 000000000060109377 has been processed and saved", logsList.get(1).getFormattedMessage());
        assertEquals(Level.INFO, logsList.get(1).getLevel());
        assertEquals("TPR Segment for Article 000000000060109377 with nodeId 1453 and PromotionId 0500032993 has been deleted in the VKAO's and MergedPriceList", logsList.get(2).getFormattedMessage());
        assertEquals(Level.INFO, logsList.get(2).getLevel());
        assertEquals("The ProductId 000000000060109377 has been processed and saved", logsList.get(3).getFormattedMessage());
        assertEquals(Level.INFO, logsList.get(3).getLevel());
    }

    @Test
    @DisplayName("Test case to verify TprDeletionProcessor.deleteTprForStoreLevelPrice is working as expected when the filteredHierarchy is zero")
    public void testProcessWithOutWithOutExpectedGln() throws IOException, ProcessingException {
        Logger testLogger = (Logger) LoggerFactory.getLogger(TprDeletionProcessor.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        testLogger.addAppender(listAppender);

        final A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsg();
        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(true)));
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(PriceMessageCreator.createBareMinimumGlnToSapSiteCodeData());
        tprDeletionProcessor.deleteTprForStoreLevelPrice(a11ReportMsg);
        verify(priceRepository, times(2)).findByProductId(any(String.class));
        verify(priceRepository, times(0)).save(any(Price.class));
        verify(priceEventProcessor, times(0)).publishEvent(any(String.class));
        Optional<Price> updatedPrice = priceRepository.findByProductId("000000000060109377");
        assertEquals("22", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500039906", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500032994", updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());


        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("NodeId 5012068011848 is not present for Article 000000000060109377 in the price collection", logsList.get(0).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(0).getLevel());
        assertEquals("NodeId 5012068014535 is not present for Article 000000000060109377 in the price collection", logsList.get(1).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(1).getLevel());
    }

    @Test
    @DisplayName("Test case to verify TprDeletionProcessor.deleteTprForStoreLevelPrice is working as expected when the filteredGlnToSapSiteCodeCache is zero")
    public void testProcessWithOutWithFilteredGlnToSapSiteCode() throws IOException, ProcessingException {
        Logger testLogger = (Logger) LoggerFactory.getLogger(TprDeletionProcessor.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        testLogger.addAppender(listAppender);

        final A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsg();
        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(false)));
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(PriceMessageCreator.createBareMinimumInValidGlnToSapSiteCodeData());
        tprDeletionProcessor.deleteTprForStoreLevelPrice(a11ReportMsg);
        verify(priceRepository, times(2)).findByProductId(any(String.class));
        verify(priceRepository, times(0)).save(any(Price.class));
        verify(priceEventProcessor, times(0)).publishEvent(any(String.class));
        Optional<Price> updatedPrice = priceRepository.findByProductId("000000000060109377");
        assertEquals("22", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500039905", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500032993", updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());


        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("Skipping the TPR Deletion for article 000000000060109377 as the Gln Mapping for the given SapSiteCode 1184 is not available", logsList.get(0).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(0).getLevel());
        assertEquals("Skipping the TPR Deletion for article 000000000060109377 as the Gln Mapping for the given SapSiteCode 1453 is not available", logsList.get(1).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(1).getLevel());
    }

    @Test
    @DisplayName("Test case to verify TprDeletionProcessor.deleteTprForStoreLevelPrice is working as expected for invalid promotion ID present in the A11 Report")
    public void testProcessForInvalidPromotionIdPresentInA11Report() throws IOException, ProcessingException {
        Logger testLogger = (Logger) LoggerFactory.getLogger(TprDeletionProcessor.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        testLogger.addAppender(listAppender);

        final A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsgWithInvalidPromotions();
        when(priceRepository.findByProductId(anyString())).thenReturn(java.util.Optional.of(PriceMessageCreator.createBareMinimumPriceMsg(false)));
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(PriceMessageCreator.createBareMinimumGlnToSapSiteCodeData());
        tprDeletionProcessor.deleteTprForStoreLevelPrice(a11ReportMsg);
        verify(priceRepository, times(2)).findByProductId(any(String.class));
        verify(priceRepository, times(0)).save(any(Price.class));
        verify(priceEventProcessor, times(0)).publishEvent(any(String.class));
        Optional<Price> updatedPrice = priceRepository.findByProductId("000000000060109377");
        assertEquals("22", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500039905", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500032993", updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());


        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("Skipping the TPR Deletion as the PriceInfoList with PromotionID 0500039911 for Article 000000000060109377 and  NodeId 1184 combination could not be found", logsList.get(0).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(0).getLevel());
        assertEquals("Skipping the TPR Deletion as the PriceInfoList with PromotionID 0500032999 for Article 000000000060109377 and  NodeId 1453 combination could not be found", logsList.get(1).getFormattedMessage());
        assertEquals(Level.DEBUG, logsList.get(1).getLevel());
    }

}
