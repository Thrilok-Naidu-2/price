package com.marksandspencer.price.handler;

import com.marksandspencer.domain.ChangeTypeEnums;
import com.marksandspencer.domain.EventMetaData;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;


@RunWith(MockitoJUnitRunner.class)
public class AdminPriceLabelUpdateEventHubHandlerTest {

	private static final String PRODUCT_ID = "87654321";

	private static final String LABEL_TYPE = "J";

	private static final String SEND_EVENTS_FLAG = "sendAdminPriceLabelUpdateEvent";

	private static final String EVENT_NAME = "AdminPriceLabelUpdated";

	private static final String URL = "price-service.dev.platform.mnscorp.net";

	private static final String BASE_URL = "baseUrl";

	private Price price = new RetailPrice();

	@Mock
	private EventHubService eventHubService;

	@InjectMocks
	private AdminPriceLabelUpdateEventHubHandler adminPriceLabelUpdateEventHubHandler;


	List<ProductAdminPriceLabel> productAdminPriceLabelList;


	@Before
	public void before() {

		productAdminPriceLabelList = new ArrayList<>();
		ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(PRODUCT_ID, LABEL_TYPE);
		productAdminPriceLabelList.add(productAdminPriceLabel);

	}

	@Test
	public void testHandlerIfEventIsEmitted() throws Exception {
		setField(adminPriceLabelUpdateEventHubHandler, BASE_URL, URL);
		setField(adminPriceLabelUpdateEventHubHandler, SEND_EVENTS_FLAG, true);

		adminPriceLabelUpdateEventHubHandler.process(price, productAdminPriceLabelList);

		verify(eventHubService, times(1)).sendEvent(any(EventMetaData.class), eq(EVENT_NAME), eq(ChangeTypeEnums.UPDATE));
	}

	@Test
	public void testHandlerIfNoEventIsEmittedWhenEventFlagNotSet() throws Exception {
		setField(adminPriceLabelUpdateEventHubHandler, BASE_URL, URL);
		setField(adminPriceLabelUpdateEventHubHandler, SEND_EVENTS_FLAG, false);
		adminPriceLabelUpdateEventHubHandler.process(price, productAdminPriceLabelList);
		verify(eventHubService, never()).sendEvent(any(EventMetaData.class), anyString(), anyObject());
	}


}
