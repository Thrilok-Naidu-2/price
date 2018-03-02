package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;


@Document(collection = "#{applicationConfig.getOffsetCollectionName() }")
public class OutOfSequenceOffset {

	@Id
	private String topic;

    @JsonProperty
    private List<String> offset;


	public OutOfSequenceOffset() {
	}

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public List<String> getOffset() {
        return offset;
    }

    public void setOffset(List<String> offset) {
        this.offset = offset;
    }

    @Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final OutOfSequenceOffset that = (OutOfSequenceOffset) o;

		return new EqualsBuilder()
				.append(offset, that.offset)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(offset)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("offset", offset)
				.toString();
	}
}
