package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.GenericPriceMessage;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class TestXStreamConfig {

    @Bean
    public XStream genericPriceMessage() {
        XStream xStream = XStreamFactory.buildXStream(GenericPriceMessage.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {GenericPriceMessage.class});
        return xStream;
    }
}
