package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.AdminPrice;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.parser.UpdateEventMessageParser;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.mongodb.client.MongoCollection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Update Event Message Parser Test")
public class UpdateEventMessageParserTest {

    PriceRepository priceRepository = mock(PriceRepository.class);

    @Value("${spring.data.mongodb.collectionName}")
    private String priceCollectionName;

    private MongoTemplate mongoTemplate = mock(MongoTemplate.class);

    private MongoCollection dbCollection = mock(MongoCollection.class);

    UpdateEventMessageParser updateEventMessageParser = new UpdateEventMessageParser(priceCollectionName, mongoTemplate);

    AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage = buildAdminPriceLabelUpdateEventMessage();

    Price price = buildPricedata();

    private AdminPriceLabelUpdateEventMessage buildAdminPriceLabelUpdateEventMessage() {
        AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage = new AdminPriceLabelUpdateEventMessage();
        List<EventMessage> eventMessages = new ArrayList<>();
        eventMessages.add(new EventMessage("0001", "N"));
        adminPriceLabelUpdateEventMessage.setEventMessages(eventMessages);
        return adminPriceLabelUpdateEventMessage;
    }

    @Test
    @DisplayName("Should Parse And Save Event Message")
    public void shouldParseAndSaveEventMessage() {
        when(mongoTemplate.getCollection(any())).thenReturn(dbCollection);
        when(priceRepository.findByProductId("0001")).thenReturn(price);
        updateEventMessageParser.updatePriceRepo(Instant.now(), adminPriceLabelUpdateEventMessage.getEventMessages().get(0));
        verify(mongoTemplate, times(1)).getCollection(priceCollectionName);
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
