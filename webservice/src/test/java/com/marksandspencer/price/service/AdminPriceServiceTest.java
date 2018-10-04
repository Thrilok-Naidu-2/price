package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHandler;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHubHandler;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class AdminPriceServiceTest {
	
    private static final String productId = "87654321";

    private static final String labelType = "J";

    private static final String UNSUPPORTED_LABEL_TYPE = "UNSUPPORTED";

    private static final String SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT = "sendAdminPriceLabelUpdateEvent";

    private static final String SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB = "sendAdminPriceLabelUpdateEventHub";

    final PriceRepository priceRepository = mock(PriceRepository.class);

    @Mock
    private AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler;

    @Mock
    private AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler;

    @InjectMocks
    private AdminPriceServiceImpl adminPriceService;

    private static final RetailPrice defaultPrice = PriceFactory.getPrice();

    private static final RetailPrice basicPrice = PriceFactory.getBasicPrice();


    @Before
    public void setup() {

        adminPriceService = new AdminPriceServiceImpl(priceRepository, adminPriceLabelUpdateEventHandler, adminPriceLabelUpdateEventHubHandler);
    }


    @Test
    public void shouldThrowExceptionWhenPriceNotFound() {
        when(priceRepository.findByProductId(productId)).thenReturn(null);
        try {
            adminPriceService.getAdminPriceByProductId(productId);
            fail("Expected an exception to be thrown as price does not exist");
        } catch (NoPriceFoundException e) {
            assertEquals("Product with id " + productId + " could not be found.", e.getMessage());
        }
    }

    @Test
    public void showThrowExceptionWhenAdminPriceNotFound() {
        when(priceRepository.findByProductId(productId)).thenReturn(basicPrice);
        try {
            adminPriceService.getAdminPriceByProductId(productId);
            fail("Expected an exception to be thrown as admin price does not exist");
        } catch (NoPriceFoundException e) {
            assertEquals("Admin price for product with ID " + productId + " could not be found.", e.getMessage());
        }
    }

    @Test
    public void shouldUpdateLabelType() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, true);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, true);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(priceRepository, times(1)).save(defaultPrice);
        assertEquals(defaultPrice.getAdminPrice().getLabelType(),labelType);
        assertNotNull(defaultPrice.getAdminPrice().getLastUpdatedTimeStamp());
        verify(adminPriceLabelUpdateEventHandler, times(1)).sendEventMessage(productAdminPriceLabelList);
        verify(adminPriceLabelUpdateEventHubHandler, times(1)).process(defaultPrice, productAdminPriceLabelList);

    }

    @Test
    public void shouldNotSendKafkaEventWhenFlagNotSet() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, false);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, true);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(priceRepository, times(1)).save(defaultPrice);
        verify(adminPriceLabelUpdateEventHandler, times(0)).sendEventMessage(productAdminPriceLabelList);
        verify(adminPriceLabelUpdateEventHubHandler, times(1)).process(defaultPrice, productAdminPriceLabelList);

    }

    @Test
    public void shouldNotSendEventToEventHubWhenFlagNotSet() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, true);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, false);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(priceRepository, times(1)).save(defaultPrice);
        verify(adminPriceLabelUpdateEventHandler, times(1)).sendEventMessage(productAdminPriceLabelList);
        verify(adminPriceLabelUpdateEventHubHandler, times(0)).process(defaultPrice, productAdminPriceLabelList);

    }

    @Test(expected = NoPriceFoundException.class)
    public void shouldThrowExceptionWhenUpdatingLabelTypeForUnavailablePrice() {
        when(priceRepository.findByProductId(productId)).thenReturn(null);
        adminPriceService.updateLabelType(productId, labelType);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionWhenUpdatingLabelTypeWithUnsupportedValue() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, UNSUPPORTED_LABEL_TYPE);
        verify(adminPriceLabelUpdateEventHandler, times(0)).sendEventMessage(any());
        verify(adminPriceLabelUpdateEventHubHandler, times(0)).process(any(), any());

    }

    @Test
    public void shouldUpdateLastUpdatedAttribute() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, labelType);
        assertNotNull(priceRepository.findByProductId(productId).getLastUpdated());
    }

}
