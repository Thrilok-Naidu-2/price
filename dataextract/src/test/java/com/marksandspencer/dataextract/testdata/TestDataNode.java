package com.marksandspencer.dataextract.testdata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class TestDataNode {

    private String nodeStringAttr;

    private Integer nodeIntAttr;

    public TestDataNode() {
    }

    public TestDataNode(String nodeStringAttr, Integer nodeIntAttr) {
        this.nodeStringAttr = nodeStringAttr;
        this.nodeIntAttr = nodeIntAttr;
    }

    public String getNodeStringAttr() {
        return nodeStringAttr;
    }

    public void setNodeStringAttr(String nodeStringAttr) {
        this.nodeStringAttr = nodeStringAttr;
    }

    public Integer getNodeIntAttr() {
        return nodeIntAttr;
    }

    public void setNodeIntAttr(Integer nodeIntAttr) {
        this.nodeIntAttr = nodeIntAttr;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        TestDataNode that = (TestDataNode) o;

        return new EqualsBuilder()
                .append(nodeStringAttr, that.nodeStringAttr)
                .append(nodeIntAttr, that.nodeIntAttr)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeStringAttr)
                .append(nodeIntAttr)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "TestDataNode{"
                + "nodeStringAttr='" + nodeStringAttr + '\''
                + ", nodeIntAttr=" + nodeIntAttr
                + '}';
    }
}
