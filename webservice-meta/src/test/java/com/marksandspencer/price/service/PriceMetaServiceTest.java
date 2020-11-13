package com.marksandspencer.price.service;



import com.marksandspencer.price.domain.response.PriceCountResponse;
import com.marksandspencer.price.repository.PriceMetaRepository;
import com.marksandspencer.price.service.impl.PriceServiceMetaImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PriceMetaServiceTest {

    private PriceMetaRepository priceMetaRepository;

    private PriceMetaService priceMetaService;

    private static final String INTERFACE_TYPE = "I0165";


    @BeforeEach
    public void setup() {
        priceMetaRepository = mock(PriceMetaRepository.class);
        priceMetaService = new PriceServiceMetaImpl(priceMetaRepository);
    }

    @Test
    public void shouldGetLocationsCount() {
        when(priceMetaRepository.countByInterfaceType(INTERFACE_TYPE)).thenReturn(100L);
        final PriceCountResponse response = priceMetaService.getPriceCount(INTERFACE_TYPE);
        assertThat(response.getCount(), is(100L));
    }



}
