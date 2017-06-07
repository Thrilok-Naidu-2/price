package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PriceServiceTest {
	
    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private final List<String> PRODUCT_IDS =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String CURRENCY = "Euro";

    private static final String PRICE_HIERARCHY = "OUTLET";

    private static final String SITE_NO = "SiteNo";

    private static final String START_DATE = "2017-11-01";

    private static final String END_DATE = "2017-11-23";

    private static final Pageable pageable = null;

    final PriceRepository priceRepository = mock(PriceRepository.class);

    final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);

    private static final Price defaultPrice = PriceFactory.getPrice();

    @Ignore
    @Test
    public void shouldGetPriceListing() {
        when(priceRepository.findAll()).thenReturn(Collections.singletonList(PriceFactory.getPrice()));

        final PageImpl<PriceListing> listing = (PageImpl<PriceListing>) priceService.getPricesListings(pageable);

        assertThat(listing.getSize(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getSiteNo(), is(SITE_NO));
        assertThat(listing.getContent().get(0).getCurrency(), is(CURRENCY));
    }

    @Test
    public void shouldGetPriceByProductId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultPrice);
        final Price price = priceService.getPriceByProductId(PRODUCT_ID);

        assertNotNull(price);
        assertThat(price.getProductId(), is(PRODUCT_ID));
        assertThat(price.getSiteNo(), is(SITE_NO));
        assertThat(price.getPriceInfoList().get(0).getCurrency(), is(CURRENCY));
        assertThat(price.getPriceInfoList().get(0).getValidFrom(), is(defaultPrice.getPriceInfoList().get(0).getValidFrom()));
        assertThat(price.getPriceInfoList().get(0).getValidTo(), is(defaultPrice.getPriceInfoList().get(0).getValidTo()));
        assertThat(price.getPriceInfoList().get(0).getAmount(), is(defaultPrice.getPriceInfoList().get(0).getAmount()));
    }

    @Test
    public void shouldAddPriceToRepository() {
        when(priceRepository.save(PriceFactory.getPrice())).thenReturn(defaultPrice);

        final Price price = priceService.addPrice(PriceFactory.getPrice());

        assertNotNull(price);
        assertThat(price.getProductId(), is(PRODUCT_ID));
        assertThat(price.getSiteNo(), is(SITE_NO));
        assertThat(price.getPriceInfoList().get(0).getCurrency(), is(CURRENCY));
        assertThat(price.getPriceInfoList().get(0).getValidFrom(), is(defaultPrice.getPriceInfoList().get(0).getValidFrom()));
        assertThat(price.getPriceInfoList().get(0).getValidTo(), is(defaultPrice.getPriceInfoList().get(0).getValidTo()));
        assertThat(price.getPriceInfoList().get(0).getAmount(), is(defaultPrice.getPriceInfoList().get(0).getAmount()));
    }

    @Test
    public void shouldUpdatePrice() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultPrice);

        priceService.updatePrice(defaultPrice);
        verify(priceRepository, times(1)).save(defaultPrice);
    }

    @Test
    public void shouldDeletePriceByPriceId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultPrice);

        priceService.deleteByProductId(PRODUCT_ID);
        verify(priceRepository, atLeastOnce()).delete(PRODUCT_ID);
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsTrue() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(defaultPrice);

        final boolean exists = priceService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsFalse() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(null);

        final boolean exists = priceService.existsByProductId(PRODUCT_ID);

        assertThat(exists, is(false));
    }

    @Test
    public void shouldGetPriceByProductIdAndStartdateAndEndDatePriceHierarchy() {

        final Price price = priceService.getPriceByProductIdAndStartDateAndEndateAndPriceHierarchy(PRODUCT_ID, PRICE_HIERARCHY, START_DATE, END_DATE);

        assertNotNull(price);
    }

    @Ignore
    @Test
    public void shouldGetPricesByProductIdsIdAndStartdateAndEndDatePriceHierarchy() {

    //    final List<Price> price = priceService.getPricesByProductIdsAndStartDateAndEndateAndPriceHierarchy(PRODUCT_IDS, PRICE_HIERARCHY, START_DATE, END_DATE);

      //  assertNotNull(price);
    }
}
