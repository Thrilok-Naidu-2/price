package com.marksandspencer.extractor.converter;

import org.dozer.CustomConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DozerLocalDateConverter implements CustomConverter {

	@Override
	public Object convert(Object destination, Object source, Class destClass, Class sourceClass) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		if (source instanceof String) {
			String sourceTime = (String) source;
			return LocalDate.parse(sourceTime, formatter);
		} else if (source instanceof LocalDate) {
			LocalDate sourceTime = (LocalDate) source;
			return sourceTime.toString();
		}
		return null;
	}
}