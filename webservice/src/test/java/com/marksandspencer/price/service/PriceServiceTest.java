package com.marksandspencer.price.service;

import org.junit.Ignore;
import org.junit.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class PriceServiceTest {
	
    private static final String productId = "1234";

    private static final String productType = "General";

    private static final String productDescription = "Trousers";

    private static final String active = "Active";

    private static final String barcode = "999999";

    private static final Pageable pageable = null;

	private final String productNo2 = "5678";

	private final List<String> productNos =  Arrays.asList(productId, productNo2);


	@Ignore
	@Test
	public void shouldGetPriceListing() {
	}


	@Ignore
	@Test
	public void shouldGetPriceByPriceId() {
    }
}
