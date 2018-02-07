package com.marksandspencer.dataextract.domain.cache;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "#{applicationConfig.getGlnToPriceListCacheCollection()}")
public class GlnToPriceListCache {

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String id;

	@JsonProperty
	@Field(value = "value")
	private String value;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

	public String getValue() {
		return value;
	}

	public void setValue(final String value) {
		this.value = value;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final GlnToPriceListCache glnToPriceListCache = (GlnToPriceListCache) o;

		return new EqualsBuilder()
				.append(id, glnToPriceListCache.id)
				.append(value, glnToPriceListCache.value)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(id)
				.append(value)
				.toHashCode();
	}

	@Override
	public String toString() {
		String str = "GlnToPriceListCache{"
				+ "id='" + id + '\''
				+ ", value=" + value
				+ '}';
		return str;
	}
}
