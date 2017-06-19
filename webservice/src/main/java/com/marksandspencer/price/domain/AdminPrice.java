package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import static java.util.Arrays.stream;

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
		if (labelTypeIsValid(labelType)) {
			this.labelType = labelType;
		}
	}

	private boolean labelTypeIsValid(final String labelType) {
		LabelType.fromValue(labelType);
		return true;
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

		private final String value;

		LabelType(final String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}

		@Override
		public String toString() {
			return this.value;
		}

		public static AdminPrice.LabelType fromValue(final String value) {
			return stream(AdminPrice.LabelType.values()).filter(type -> type.getValue().equals(value)).findFirst().orElse(null);
		}

		public static boolean isValid(final String value) {
			return fromValue(value) != null;
		}
	}
}
