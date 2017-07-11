package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AdminPriceServiceTest {
	
    private static final String productId = "87654321";

    private static final String labelType = "J";

    private static final String UNSUPPORTED_LABEL_TYPE = "UNSUPPORTED";

    final PriceRepository priceRepository = mock(PriceRepository.class);

    final AdminPriceServiceImpl adminPriceService = new AdminPriceServiceImpl(priceRepository);

    private static final Price defaultPrice = PriceFactory.getPrice();

    @Test(expected = NoPriceFoundException.class)
    public void shouldThrowExceptionWhenPriceNotFound() {
        when(priceRepository.findByProductId(productId)).thenReturn(null);
        adminPriceService.getAdminPriceByProductId(productId);
    }

    @Test
    public void shouldUpdateLabelType() {
        when(priceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.getAdminPrice().setLabelType(labelType);
        verify(priceRepository, times(1)).save(defaultPrice);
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
    }

}
