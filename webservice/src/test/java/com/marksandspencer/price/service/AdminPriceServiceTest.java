package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.AdminPriceRepository;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AdminPriceServiceTest {
	
    private static final String productId = "87654321";

    private static final String labelType = "J";

    private static final String UNSUPPORTED_LABEL_TYPE = "UNSUPPORTED";

    final AdminPriceRepository adminPriceRepository = mock(AdminPriceRepository.class);

    final AdminPriceServiceImpl adminPriceService = new AdminPriceServiceImpl(adminPriceRepository);

    private static final AdminPrice defaultPrice = PriceFactory.getAdminPrice();

    @Test
    public void shouldGetPriceByProductId() {
        when(adminPriceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        final AdminPrice price = adminPriceService.getAdminPriceByProductId(productId);

        assertNotNull(price);
        assertThat(price.getProductId(), is(productId));
        assertThat(price.getLabelType(), is(labelType));
    }

    @Test(expected = NoPriceFoundException.class)
    public void shouldThrowExceptionWhenPriceNotFound() {
        when(adminPriceRepository.findByProductId(productId)).thenReturn(null);
        adminPriceService.getAdminPriceByProductId(productId);
    }

    @Test
    public void shouldUpdateLabelType() {
        when(adminPriceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, labelType);
        defaultPrice.setLabelType(labelType);
        verify(adminPriceRepository, times(1)).save(defaultPrice);
    }

    @Test(expected = NoPriceFoundException.class)
    public void shouldThrowExceptionWhenUpdatingLabelTypeForUnavailablePrice() {
        when(adminPriceRepository.findByProductId(productId)).thenReturn(null);
        adminPriceService.updateLabelType(productId, labelType);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionWhenUpdatingLabelTypeWithUnsupportedValue() {
        when(adminPriceRepository.findByProductId(productId)).thenReturn(defaultPrice);
        adminPriceService.updateLabelType(productId, UNSUPPORTED_LABEL_TYPE);
    }

}
