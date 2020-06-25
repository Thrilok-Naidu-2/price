package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHandler;
import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHubHandler;
import com.marksandspencer.price.repository.AdminPriceRepositoryImpl;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
@DisplayName("Admin Price Service Test")
public class AdminPriceServiceTest {

    private static final String productId = "87654321";

    private static final String labelType = "J";

    private static final String UNSUPPORTED_LABEL_TYPE = "UNSUPPORTED";

    private static final String SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT = "sendAdminPriceLabelUpdateEvent";

    private static final String SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB = "sendAdminPriceLabelUpdateEventHub";

    final PriceRepository priceRepository = mock(PriceRepository.class);

    final AdminPriceRepositoryImpl adminPriceRepositoryImpl = mock(AdminPriceRepositoryImpl.class);

    @Mock
    private AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler;

    @Mock
    private AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler;

    @InjectMocks
    private AdminPriceServiceImpl adminPriceService;

    private static final RetailPrice defaultPrice = PriceFactory.getPrice();

    private static final RetailPrice basicPrice = PriceFactory.getBasicPrice();

    @BeforeEach
    public void setup() {
        adminPriceService = new AdminPriceServiceImpl(priceRepository, adminPriceRepositoryImpl, adminPriceLabelUpdateEventHandler, adminPriceLabelUpdateEventHubHandler);
    }

    @Test
    @DisplayName("Should Throw Exception When Price Not Found")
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
    @DisplayName("Show Throw Exception When Admin Price Not Found")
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
    @DisplayName("Should Update Label Type")
    public void shouldUpdateLabelType() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, true);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, true);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(adminPriceRepositoryImpl, times(1)).updateAdminPrice(productId, labelType);
        assertEquals(defaultPrice.getAdminPrice().getLabelType(), labelType);
        assertNotNull(defaultPrice.getAdminPrice().getLastUpdatedTimeStamp());
        verify(adminPriceLabelUpdateEventHubHandler, times(1)).process(productId, productAdminPriceLabelList);
    }

    @Test
    @DisplayName("Should Not Send Kafka Event When Flag Not Set")
    public void shouldNotSendKafkaEventWhenFlagNotSet() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, false);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, true);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(adminPriceRepositoryImpl, times(1)).updateAdminPrice(productId, labelType);
        verify(adminPriceLabelUpdateEventHandler, times(0)).sendEventMessage(productAdminPriceLabelList);
        verify(adminPriceLabelUpdateEventHubHandler, times(1)).process(productId, productAdminPriceLabelList);
    }

    @Test
    @DisplayName("Should Not Send Event To Event Hub When Flag Not Set")
    public void shouldNotSendEventToEventHubWhenFlagNotSet() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENT, true);
        setField(adminPriceService, SEND_ADMIN_PRICE_LABEL_UPDATE_EVENTHUB, false);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);
        productAdminPriceLabelList.add(productAdminPriceLabel);
        verify(adminPriceRepositoryImpl, times(1)).updateAdminPrice(productId, labelType);
        verify(adminPriceLabelUpdateEventHubHandler, times(0)).process(productId, productAdminPriceLabelList);
    }

    @Test
    @DisplayName("Should Throw Exception When Updating Label Type For Unavailable Price")
    public void shouldThrowExceptionWhenUpdatingLabelTypeForUnavailablePrice() {
        assertThrows(NoPriceFoundException.class, () -> {
            when(priceRepository.findByProductId(productId)).thenReturn(null);
            adminPriceService.updateLabelType(productId, labelType);
        });
    }

    @Test
    @DisplayName("Should Throw Exception When Updating Label Type With Unsupported Value")
    public void shouldThrowExceptionWhenUpdatingLabelTypeWithUnsupportedValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
            adminPriceService.updateLabelType(productId, UNSUPPORTED_LABEL_TYPE);
            verify(adminPriceLabelUpdateEventHandler, times(0)).sendEventMessage(any());
            verify(adminPriceLabelUpdateEventHubHandler, times(0)).process(any(), any());
        });
    }

    @Test
    @DisplayName("Should Update Last Updated Attribute")
    public void shouldUpdateLastUpdatedAttribute() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, labelType);
        assertNotNull(priceRepository.findByProductId(productId).getAdminPrice().getLastUpdatedTimeStamp());
    }
}
