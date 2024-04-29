package com.marksandspencer.extractor.converter;

import org.dozer.CustomConverter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;


public class DozerTimestampConverter implements CustomConverter {

	@Override
	public Object convert(Object destination, Object source, Class destClass, Class sourceClass) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
		if (source instanceof String) {
			String sourceTime = (String) source;
			TemporalAccessor temporalAccessor = formatter.parse(sourceTime);
			return LocalDateTime.from(temporalAccessor).toInstant(ZoneOffset.UTC);
		} else if (source instanceof Instant) {
			Instant sourceTime = (Instant) source;
			return sourceTime.toString();
		}
		return null;
	}
}