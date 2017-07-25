package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.price.service.PriceService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PriceWebControllerTest {

	@Mock
	private PriceService priceServiceMock;

	@InjectMocks
	private PriceWebController priceWebController;

	private MockMvc mockMvc;

    private static final String LISTING = "listing";

    private static final String  PRODUCT_ID = "8A9B001";

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		this.mockMvc = MockMvcBuilders.standaloneSetup(priceWebController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler()).build();
	}

    @Test
    public void shouldGetPriceListing() throws Exception {
        final Page<PriceListing> listing = PriceFactory.getPriceList();
        final PageRequest pageRequest = new PageRequest(0, 7);
        given(priceServiceMock.getPricesListings(any())).willReturn(PriceFactory.getPriceList());
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("price"))
                .andExpect(model().attribute(LISTING, is(listing)))
                .andExpect(model().attributeExists(LISTING));

    }


    private PriceForm getPriceForm() {
        final PriceForm priceForm = new PriceForm();
        priceForm.setProductId(PRODUCT_ID);
        return priceForm;
    }
}
