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

import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PriceServiceTest {
	
    private static final String articleNo = "123400";

    private static final String priceType = "price type";

    private static final String priceDescription = "price description";

    private static final String priceHierarchy = "OUTLET";

    private static final String startDate = "2017-11-01";

    private static final String endDate = "2017-11-23";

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
        assertThat(listing.getContent().get(0).getArticleNo(), is(articleNo));
        assertThat(listing.getContent().get(0).getPriceType(), is(priceType));
        assertThat(listing.getContent().get(0).getPriceDescription(), is(priceDescription));
    }

    @Test
    public void shouldGetPriceByArticleNo() {
        when(priceRepository.findByArticleNo(articleNo)).thenReturn(defaultPrice);
        final Price price = priceService.getPriceByArticleNo(articleNo);

        assertNotNull(price);
        assertThat(price.getArticleNo(), is(articleNo));
        assertThat(price.getPriceType(), is(priceType));
        assertThat(price.getPriceDescription(), is(priceDescription));
        assertThat(price.getPriceHierarchy(), is(PriceHierarchy.OUTLET));
        assertThat(price.getPriceInfoList().get(0).getValidFrom(), is(defaultPrice.getPriceInfoList().get(0).getValidFrom()));
        assertThat(price.getPriceInfoList().get(0).getValidTo(), is(defaultPrice.getPriceInfoList().get(0).getValidTo()));
        assertThat(price.getPriceInfoList().get(0).getAmount(), is(defaultPrice.getPriceInfoList().get(0).getAmount()));
    }

    @Test
    public void shouldAddPriceToRepository() {
        when(priceRepository.save(PriceFactory.getPrice())).thenReturn(defaultPrice);

        final Price price = priceService.addPrice(PriceFactory.getPrice());

        assertNotNull(price);
        assertThat(price.getArticleNo(), is(articleNo));
        assertThat(price.getPriceType(), is(priceType));
        assertThat(price.getPriceDescription(), is(priceDescription));
        assertThat(price.getPriceHierarchy(), is(PriceHierarchy.OUTLET));
        assertThat(price.getPriceInfoList().get(0).getValidFrom(), is(defaultPrice.getPriceInfoList().get(0).getValidFrom()));
        assertThat(price.getPriceInfoList().get(0).getValidTo(), is(defaultPrice.getPriceInfoList().get(0).getValidTo()));
        assertThat(price.getPriceInfoList().get(0).getAmount(), is(defaultPrice.getPriceInfoList().get(0).getAmount()));
    }

    @Test
    public void shouldUpdatePrice() {
        when(priceRepository.findByArticleNo(articleNo)).thenReturn(defaultPrice);

        priceService.updatePrice(defaultPrice);
        verify(priceRepository, times(1)).save(defaultPrice);
    }

    @Test
    public void shouldDeletePriceByPriceId() {
        when(priceRepository.findByArticleNo(articleNo)).thenReturn(defaultPrice);

        priceService.deleteByArticleNo(articleNo);
        verify(priceRepository, atLeastOnce()).delete(articleNo);
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsTrue() {
        when(priceRepository.findByArticleNo(articleNo)).thenReturn(defaultPrice);

        final boolean exists = priceService.existsByArticleNo(articleNo);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsFalse() {
        when(priceRepository.findByArticleNo(articleNo)).thenReturn(null);

        final boolean exists = priceService.existsByArticleNo(articleNo);

        assertThat(exists, is(false));
    }

    @Test
    public void shouldGetPriceByPriceIdAndPriceHierarchy() {

        final Price price = priceService.getPriceByArticleNoAndPriceHierarchy(articleNo, priceHierarchy);

        assertNotNull(price);
    }

    @Test
    public void shouldGetPriceByPriceIdAndStartdateAndEndDatePriceHierarchy() {

        final Price price = priceService.getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(articleNo, priceHierarchy, startDate, endDate);

        assertNotNull(price);
    }
}
