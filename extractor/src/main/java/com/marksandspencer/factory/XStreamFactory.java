package com.marksandspencer.factory;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.helper.date.converter.InstantConverter;
import com.marksandspencer.helper.date.converter.LocalDateConverter;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;

public class XStreamFactory {

    public static XStream buildXStreamWithClassAlias(final Class className, final String classAliasName) {
        final XStream xStream = buildXStream();
        xStream.alias(classAliasName, className);
        return xStream;
    }

    public static XStream buildXStream() {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(I0020Message.class);
        xStream.ignoreUnknownElements();

        final LocalDateConverter dateConverter = new LocalDateConverter();
        xStream.registerConverter(dateConverter);
        final InstantConverter instantConverter = new InstantConverter();
        xStream.registerConverter(instantConverter);

        return xStream;
    }

}
