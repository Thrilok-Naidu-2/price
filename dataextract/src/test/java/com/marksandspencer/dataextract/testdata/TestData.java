package com.marksandspencer.dataextract.testdata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class TestData {

    private String stringAttr;

    private Integer intAttr;

    private List<TestDataNode> nodes;

    public TestData() {
    }

    public TestData(String stringAttr, Integer intAttr, List<TestDataNode> nodes) {
        this.stringAttr = stringAttr;
        this.intAttr = intAttr;
        this.nodes = nodes;
    }

    public String getStringAttr() {
        return stringAttr;
    }

    public void setStringAttr(String stringAttr) {
        this.stringAttr = stringAttr;
    }

    public Integer getIntAttr() {
        return intAttr;
    }

    public void setIntAttr(Integer intAttr) {
        this.intAttr = intAttr;
    }

    public List<TestDataNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<TestDataNode> nodes) {
        this.nodes = nodes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        TestData testData = (TestData) o;

        return new EqualsBuilder()
                .append(stringAttr, testData.stringAttr)
                .append(intAttr, testData.intAttr)
                .append(nodes, testData.nodes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(stringAttr)
                .append(intAttr)
                .append(nodes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "TestData{"
                + "stringAttr='" + stringAttr + '\''
                + ", intAttr=" + intAttr
                + ", nodes=" + nodes
                + '}';
    }
}
