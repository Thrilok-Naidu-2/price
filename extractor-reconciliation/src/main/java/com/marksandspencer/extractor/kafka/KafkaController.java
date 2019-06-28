package com.marksandspencer.extractor.kafka;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/recon/v1")
public class KafkaController {

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @RequestMapping(value = "/stop")
    public ResponseEntity stop() {
        MessageListenerContainer listenerContainer = kafkaListenerEndpointRegistry.getListenerContainer("reconciliation-listener");
        logger.info("reconciliation-listener Stopped");
        listenerContainer.stop();
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "/start")
    public ResponseEntity start() {
        MessageListenerContainer listenerContainer = kafkaListenerEndpointRegistry.getListenerContainer("reconciliation-listener");
        logger.info("reconciliation-listener Started");
        listenerContainer.start();
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
