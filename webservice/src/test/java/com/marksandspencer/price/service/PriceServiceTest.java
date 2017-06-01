package com.marksandspencer.price.service;

import com.marksandspencer.price.domain.Price;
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
	
    private static final String priceId = "1234";

    private static final String priceType = "price type";

    private static final String priceDescription = "price description";

    private static final Pageable pageable = null;

    @Ignore
    @Test
    public void shouldGetPriceListing() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.findAll()).thenReturn(Collections.singletonList(PriceFactory.getPrice()));

        final PageImpl<PriceListing> listing = (PageImpl<PriceListing>) priceService.getPricesListings(pageable);

        assertThat(listing.getSize(), is(1));
        assertThat(listing.getContent().get(0).getArticleNo(), is(priceId));
        assertThat(listing.getContent().get(0).getPriceType(), is(priceType));
        assertThat(listing.getContent().get(0).getPriceDescription(), is(priceDescription));
    }

    @Test
    public void shouldGetPriceByPriceId() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.findByArticleNo(priceId)).thenReturn(PriceFactory.getPrice());
        final Price price = priceService.getPriceByArticleNo(priceId);

        assertNotNull(price);
        assertThat(price.getArticleNo(), is(priceId));
        assertThat(price.getPriceType(), is(priceType));
        assertThat(price.getPriceDescription(), is(priceDescription));
    }

    @Test
    public void shouldAddPriceToRepository() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.save(PriceFactory.getPrice())).thenReturn(PriceFactory.getPrice());

        final Price price = priceService.addPrice(PriceFactory.getPrice());

        assertNotNull(price);
        assertThat(price.getArticleNo(), is(priceId));
        assertThat(price.getPriceType(), is(priceType));
        assertThat(price.getPriceDescription(), is(priceDescription));
    }

    @Test
    public void shouldUpdatePrice() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        final Price price = PriceFactory.getPrice();
        when(priceRepository.findByArticleNo(priceId)).thenReturn(price);

        priceService.updatePrice(price);
        verify(priceRepository, times(1)).save(price);
    }

    @Test
    public void shouldDeletePriceByPriceId() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.findByArticleNo(priceId)).thenReturn(PriceFactory.getPrice());

        priceService.deleteByArticleNo(priceId);
        verify(priceRepository, atLeastOnce()).delete(priceId);
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsTrue() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.findByArticleNo(priceId)).thenReturn(PriceFactory.getPrice());

        final boolean exists = priceService.existsByArticleNo(priceId);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfPriceExistsByPriceId_IsFalse() {
        final PriceRepository priceRepository = mock(PriceRepository.class);
        final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository);
        when(priceRepository.findByArticleNo(priceId)).thenReturn(null);

        final boolean exists = priceService.existsByArticleNo(priceId);

        assertThat(exists, is(false));
    }

    @Ignore
    @Test
    public void shouldGetPriceByPriceIdAndPriceHierarchy(){

    }

    @Ignore
    @Test
    public void shouldGetPriceByPriceIdAndStartdateAndEndDatePriceHierarchy(){

    }
}
