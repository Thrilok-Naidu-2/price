package com.marksandspencer.price.component;

import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHandler;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHubHandler;
import com.marksandspencer.price.repository.AdminPriceRepositoryImpl;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("Kafka Caller Test")
public class KafkaCallerTest {

    private static final String productId = "87654321";

    private static final String labelType = "J";

    private static AdminPriceServiceImpl adminPriceService;

    PriceRepository priceRepository = mock(PriceRepository.class);

    AdminPriceRepositoryImpl adminPriceRepositoryImpl = mock(AdminPriceRepositoryImpl.class);

    AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler = mock(AdminPriceLabelUpdateEventHandler.class);

    AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler = mock(AdminPriceLabelUpdateEventHubHandler.class);

    @BeforeEach
    public void setup() {
        adminPriceService = new AdminPriceServiceImpl(priceRepository, adminPriceRepositoryImpl, adminPriceLabelUpdateEventHandler, adminPriceLabelUpdateEventHubHandler);
    }

    @Test
    @DisplayName("Should Update Kafka Async")
    public void shouldUpdateKafkaAsync() {
        KafkaCaller kafkaCaller = new KafkaCaller(adminPriceService.createProductAdminPriceLabelList(productId, labelType), adminPriceLabelUpdateEventHandler);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future future = executor.submit(kafkaCaller);
        while (!future.isDone()) {
        }
        verify(adminPriceLabelUpdateEventHandler, times(1)).sendEventMessage(adminPriceService.createProductAdminPriceLabelList(productId, labelType));
    }
}
