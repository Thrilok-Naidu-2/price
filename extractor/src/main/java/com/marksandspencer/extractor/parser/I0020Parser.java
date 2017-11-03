package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.stereotype.Component;

@Component
public class I0020Parser {


	public I0020Message parse(final String xmlMessage) {
		final XStream xStream = XStreamFactory.buildXStream(I0020Message.class);
		return (I0020Message) xStream.fromXML(xmlMessage);
	}
}
