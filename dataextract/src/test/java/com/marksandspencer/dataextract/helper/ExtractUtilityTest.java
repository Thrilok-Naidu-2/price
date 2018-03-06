package com.marksandspencer.dataextract.helper;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.testdata.TestData;
import com.marksandspencer.dataextract.testdata.TestDataFactory;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ExtractUtilityTest {

    private static final String TEMP_JSON_FILE_NAME = "anyfilename";

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir", ".");

    private ExtractUtility extractUtility;

    @Before
    public void setup() {
        extractUtility = new ExtractUtility(TEMP_DIR, TEMP_JSON_FILE_NAME);
    }

    @Test
    public void noExceptionForNullInputData() throws IOException {

        List<TestData> inputData = null;

        String jsonFile = extractUtility.createJsonFile(inputData);

        cleanUp(jsonFile);
    }

    @Test
    public void createJsonFile() throws IOException {

        List<TestData> inputData = TestDataFactory.buildTestDataAsList();

        String jsonFile = extractUtility.createJsonFile(inputData);

        List<TestData> deserializedJsonFileContent = deserialize(jsonFile);

        assertEquals(inputData, deserializedJsonFileContent);

        cleanUp(jsonFile);
    }

    private List<TestData> deserialize(String jsonFile) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(new File(jsonFile), new TypeReference<List<TestData>>() {
        });
    }

    private void cleanUp(String jsonFile) {
        new File(jsonFile).delete();
    }

}