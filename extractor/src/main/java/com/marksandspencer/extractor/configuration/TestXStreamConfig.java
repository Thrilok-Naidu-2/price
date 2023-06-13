package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.GenericPriceMessage;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class TestXStreamConfig {

    @Bean
    public XStream i0020XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0020Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0020Message.class});
        return xStream;
    }

    @Bean
    public XStream i0165XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0165Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0165Message.class});
        return xStream;
    }

    @Bean
    public XStream i0036XStream() {
        XStream xStream = XStreamFactory.buildXStream(I0036Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0036Message.class});
        return xStream;
    }

    @Bean
    public XStream genericPriceMessage() {
        XStream xStream = XStreamFactory.buildXStream(GenericPriceMessage.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {GenericPriceMessage.class});
        return xStream;
    }
}
