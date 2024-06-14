package com.marksandspencer.extractor.processor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.marksandspencer.extractor.configuration.ApplicationConfig;

import com.marksandspencer.extractor.domain.event.DocumentKey;
import com.marksandspencer.extractor.domain.event.Id;
import com.marksandspencer.extractor.domain.event.MongoEvent;
import com.marksandspencer.extractor.domain.event.Namespace;
import com.marksandspencer.extractor.domain.event.ClusterTime;
import com.marksandspencer.extractor.domain.event.Timestamp;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;


@Component
public class PriceEventProcessor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    protected KafkaMessageSender kafkaMessageSender;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private PriceRepository priceRepository;

    private Gson gson = new GsonBuilder().registerTypeAdapter(Instant.class, (JsonSerializer<Instant>) (instant, type, context) ->
            new JsonPrimitive(instant.toEpochMilli()))
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (localDate, type, context) ->
                    new JsonPrimitive(localDate.toEpochSecond(LocalTime.MIDNIGHT, ZoneOffset.UTC) * 1000)).create();

    public void publishEvent(String productId) {
        Optional<Price> price = priceRepository.findByProductId(productId);
        String eventId = UUID.randomUUID().toString();

        try {
            String priceJson = gson.toJson(price.get());
            MongoEvent mongoEvent = new MongoEvent(new Id(eventId), "update", Document.parse(priceJson),
                    new Namespace(applicationConfig.getDatabase(), applicationConfig.getCollectionName()), new DocumentKey(productId), new ClusterTime(new Timestamp(System.currentTimeMillis() / 1000, 0)));
            kafkaMessageSender.sendMessage(mongoEvent);
        } catch (Exception e) {
            logger.error("Exception in generating and producing event ", e);
        }

    }
}
