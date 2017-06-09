package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.annotation.JsonValue;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashMap;
import java.util.Map;

/**
 * This class holds the full details of the price objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"labelType"
		})
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// These Json fields create a wrapper to send back the expected object
@JsonRootName(value = "adminProduct")
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("adminProduct")
// This is the annotation for MongoDB
@Document(collection = "Price")
public class AdminPrice {

	@JsonProperty(value = "productId")
	@Id
	@Field(value = "_id")
	private String productId;

	@JsonProperty(defaultValue = "")
	@Field(value = "labelType")
	private String labelType;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public String getLabelType() {
		return labelType;
	}

	public void setLabelType(final String labelType) {
		this.labelType = labelType;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final AdminPrice adminPrice = (AdminPrice) o;

		return new EqualsBuilder()
				.append(productId, adminPrice.productId)
				.append(labelType, adminPrice.labelType)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productId)
				.append(labelType)
				.toHashCode();
	}

	@Override
	public String toString() {
		return "adminProduct{"
				+ "productId=" + productId
				+ ", labelType="
				+ labelType
				+ "}";
	}

	public enum LabelType {

		J("J"),
		N("N"),
		EMPTY("");

		private static final Map<String, LabelType> CONSTANTS = new HashMap<String, LabelType>();

		private final String value;

		static {
			for (AdminPrice.LabelType c: values()) {
				CONSTANTS.put(c.value, c);
			}
		}

		private LabelType(final String value) {
			this.value = value;
		}

		@Override
		public String toString() {
			return this.value;
		}

		@JsonValue
		public String value() {
			return this.value;
		}

		@JsonCreator
		public static AdminPrice.LabelType fromValue(final String value) {
			final AdminPrice.LabelType constant = CONSTANTS.get(value);
			if (constant == null) {
				throw new IllegalArgumentException(value);
			} else {
				return constant;
			}
		}

	}
}
