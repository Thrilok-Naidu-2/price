package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PriceEvent {

	private String id;

	private String datacontenttype;

	private String source;

	private String specversion;

	private String subject;

	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant time;

	private String type;

	private Data data;

	private String idoc;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}

	public String getDatacontenttype() {
		return datacontenttype;
	}

	public void setDatacontenttype(final String datacontenttype) {
		this.datacontenttype = datacontenttype;
	}

	public String getSource() {
		return source;
	}

	public void setSource(final String source) {
		this.source = source;
	}

	public String getSpecversion() {
		return specversion;
	}

	public void setSpecversion(final String specversion) {
		this.specversion = specversion;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(final String subject) {
		this.subject = subject;
	}

	public Data getData() {
		return data;
	}

	public void setData(final Data data) {
		this.data = data;
	}

	public Instant getTime() {
		return time;
	}

	public void setTime(final Instant time) {
		this.time = time;
	}

	public String getType() {
		return type;
	}

	public void setType(final String type) {
		this.type = type;
	}

	public String getIdoc() {
		return idoc;
	}

	public void setIdoc(final String idoc) {
		this.idoc = idoc;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PriceEvent that = (PriceEvent) o;
		return new EqualsBuilder()
				.append(id, that.id)
				.append(data, that.data)
				.append(datacontenttype, that.datacontenttype)
				.append(source, that.source)
				.append(specversion, that.specversion)
				.append(subject, that.subject)
				.append(time, that.time)
				.append(type, that.type)
				.append(idoc, that.idoc)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(id)
				.append(data)
				.append(datacontenttype)
				.append(source)
				.append(specversion)
				.append(subject)
				.append(time)
				.append(type)
				.append(idoc)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("id", id)
				.append("data", data)
				.append("datacontenttype", datacontenttype)
				.append("source", source)
				.append("specversion", specversion)
				.append("subject", subject)
				.append("time", time)
				.append("type", type)
				.append("idoc", idoc)
				.toString();
	}


	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	public static class Data {
		private Price price;

		public Price getPrice() {
			return price;
		}

		public void setPrice(final Price price) {
			this.price = price;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			Data that = (Data) o;
			return new EqualsBuilder()
					.append(price, that.price)
					.isEquals();
		}

		@Override
		public int hashCode() {
			return new HashCodeBuilder(17, 37)
					.append(price)
					.toHashCode();
		}

		@Override
		public String toString() {
			return new ToStringBuilder(this)
					.append("price", price)
					.toString();
		}


	}


}