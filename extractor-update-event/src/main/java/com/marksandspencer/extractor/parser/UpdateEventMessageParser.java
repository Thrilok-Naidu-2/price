package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.AdminPriceLabelUpdateEventMessage;
import com.marksandspencer.extractor.domain.persistence.AdminPrice;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;


@Qualifier("UpdateEventMessageParser")
@Component
public class UpdateEventMessageParser implements MessageParser<AdminPriceLabelUpdateEventMessage> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private final PriceRepository priceRepository;

    public UpdateEventMessageParser(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }


    @Override
    public void parseAndSaveEventMessage(AdminPriceLabelUpdateEventMessage adminPriceLabelUpdateEventMessage) {
        adminPriceLabelUpdateEventMessage.getEventMessages().forEach(eventmessage -> updatePriceRepo(adminPriceLabelUpdateEventMessage.getEventTime(), eventmessage));

    }


    public void updatePriceRepo(Instant eventTime, AdminPriceLabelUpdateEventMessage.EventMessage eventMessage) {
        final Price price = priceRepository.findByProductId(eventMessage.getProductId());
        MDC.put("productId", eventMessage.getProductId());
        initializeAdminPriceToPrice(price);
        AdminPrice adminPrice = price.getAdminPrice();
        if (AdminPrice.LabelType.fromValue(eventMessage.getLabelType()) == null) {
            throw new IllegalArgumentException(eventMessage.getLabelType() + " is not a supported label type.");
        }
        adminPrice.setLabelType(eventMessage.getLabelType());
        adminPrice.setLastUpdatedTimeStamp(eventTime);
        price.setAdminPrice(adminPrice);
        priceRepository.save(price);

    }

    private void initializeAdminPriceToPrice(final Price price) {
        AdminPrice adminPrice = price.getAdminPrice();
        if (adminPrice == null) {
            adminPrice = new AdminPrice();
            price.setAdminPrice(adminPrice);
        }
    }
}