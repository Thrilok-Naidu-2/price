package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.stereotype.Component;

@Component
public class I0036Parser {


	public I0036Message parse(final String xmlMessage) {
		final XStream xStream = XStreamFactory.buildXStream(I0036Message.class);
		return (I0036Message) xStream.fromXML(xmlMessage);
	}
}
