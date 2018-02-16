package com.marksandspencer.dataextract.testdata;

import java.util.List;

import static java.util.Arrays.asList;

public class TestDataFactory {
    
    public static List<TestData> buildTestDataAsList() {
        TestDataNode node11 = new TestDataNode("testDataNode11", 11);
        TestDataNode node12 = new TestDataNode("testDataNode12", 12);

        TestData testData1 = new TestData("testData1", 1, asList(node11, node12));

        TestDataNode node21 = new TestDataNode("testDataNode21", 21);
        TestDataNode node22 = new TestDataNode("testDataNode22", 22);

        TestData testData2 = new TestData("testData2", 2, asList(node21, node22));

        return asList(testData1, testData2);
    }
}
