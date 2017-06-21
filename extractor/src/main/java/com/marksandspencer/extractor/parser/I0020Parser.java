package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.helper.date.LocalDateConverter;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import org.springframework.stereotype.Component;

@Component
public class I0020Parser {

	public I0020Message parse(final String xmlMessage) {
		final XStream xStream = new XStream(new StaxDriver());
		xStream.processAnnotations(I0020Message.class);
		xStream.ignoreUnknownElements();

		final LocalDateConverter dateConverter = new LocalDateConverter();
		xStream.registerConverter(dateConverter);
		final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
		xStream.registerConverter(dateTimeConverter);
		return (I0020Message) xStream.fromXML(xmlMessage);
	}
}
