package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.factory.PriceFactory;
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
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    private static final String PRICE_TYPE = "priceType";

    private static final String PRICE_DESCRIPTION = "priceDescription";

    private static final String  ARTICLE_NO = "8A9B001";

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		this.mockMvc = MockMvcBuilders.standaloneSetup(priceWebController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();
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

    @Test
    public void shouldAddPrice() throws Exception {
        final PriceForm priceForm = getPriceForm();
        final Price price = PriceFactory.createPrice(priceForm);
        given(priceServiceMock.addPrice(any())).willReturn(price);
        mockMvc.perform(post("/save/").param("articleNo", priceForm.getArticleNo())
                .param(PRICE_TYPE, priceForm.getPriceType())
                .param(PRICE_DESCRIPTION, priceForm.getPriceDescription()))
                .andExpect(status().is3xxRedirection());
        verify(priceServiceMock, atLeastOnce()).addPrice(any());
    }

    @Test
    public void shouldDeletePrice() throws Exception {
        mockMvc.perform(post("/delete/{articleNo}", ARTICLE_NO))
                .andExpect(status().is3xxRedirection());
        verify(priceServiceMock, atLeastOnce()).deleteByArticleNo(ARTICLE_NO);
    }

    private PriceForm getPriceForm() {
        final PriceForm priceForm = new PriceForm();
        priceForm.setArticleNo(ARTICLE_NO);
        priceForm.setPriceDescription(PRICE_DESCRIPTION);
        priceForm.setPriceType(PRICE_TYPE);
        return priceForm;
    }


}
