package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;
import com.marksandspencer.extractor.domain.persistence.AdminPrice;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class UpdateEventMessageParserTest {

    private final PriceRepository priceRepository = mock(PriceRepository.class);

    UpdateEventMessageParser updateEventMessageParser = new UpdateEventMessageParser(priceRepository);

    AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage = buildAdminPriceLabelUpdateEventMessage();

    Price price = buildPricedata();

    private AdminPriceLabelUpdateEventMessage buildAdminPriceLabelUpdateEventMessage() {
        AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage = new  AdminPriceLabelUpdateEventMessage();
        List<AdminPriceLabelUpdateEventMessage.EventMessage> eventMessages = new ArrayList<>();
        eventMessages.add(new AdminPriceLabelUpdateEventMessage.EventMessage("0001" , "N"));
        adminPriceLabelUpdateEventMessage.setEventMessages(eventMessages);
        return adminPriceLabelUpdateEventMessage;
    }

    @Test
    public void shouldparseandsaveeventmessage() {
        when(priceRepository.findByProductId("0001")).thenReturn(price);
        updateEventMessageParser.updatePriceRepo(Instant.now(), adminPriceLabelUpdateEventMessage.getEventMessages().get(0) );
        verify(priceRepository, times(1)).save(price);

    }

    private Price buildPricedata() {
        final Price price = new Price();
        price.setProductId("0001");
        AdminPrice adminPrice = new AdminPrice();
        adminPrice.setLabelType("N");
        adminPrice.setLastUpdatedTimeStamp(Instant.now());
        price.setAdminPrice(adminPrice);
        return price;
    }
}
