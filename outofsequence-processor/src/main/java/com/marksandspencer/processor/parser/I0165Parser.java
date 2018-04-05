package com.marksandspencer.processor.parser;

import com.marksandspencer.processor.domain.kafka.I0165Message;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.stereotype.Component;

@Component
public class I0165Parser {

	public I0165Message parse(final String xmlMessage) {
		final XStream xStream = XStreamFactory.buildXStream(I0165Message.class);
		return (I0165Message) xStream.fromXML(xmlMessage);
	}

}
