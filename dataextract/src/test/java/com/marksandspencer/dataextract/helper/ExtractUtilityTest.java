package com.marksandspencer.dataextract.helper;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.testdata.TestData;
import com.marksandspencer.dataextract.testdata.TestDataFactory;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.zip.GZIPInputStream;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;

public class ExtractUtilityTest {

    private static final String TEMP_JSON_FILE_NAME = "anyfilename";

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir", ".");

    public static final String TEMP_UNZIP_FILE = "unzipFile";

    private byte[] buffer = new byte[1024];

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

    @Test
    public void mergeAndCompressJsonArrayChunkFiles() throws IOException {

        List<TestData> inputData = TestDataFactory.buildTestDataAsList();

        String mergedFilePath = extractUtility.createJsonFile(inputData);
        String zippedFilePath = extractUtility.compress(mergedFilePath);

        String unzippedFilePath = unZipFile(zippedFilePath);

        List<TestData> deserializedJsonFileContent = deserialize(unzippedFilePath);

        assertEquals(inputData, deserializedJsonFileContent);

        //cleanup
        cleanUp(mergedFilePath);
        cleanUp(zippedFilePath);
        cleanUp(unzippedFilePath);

    }

    private String unZipFile(String mergedFilePath) throws IOException {
        String unzippedFilePath = createTempFile(TEMP_UNZIP_FILE);

        try (
                GZIPInputStream gzis = new GZIPInputStream(new FileInputStream(mergedFilePath));
                FileOutputStream out = new FileOutputStream(unzippedFilePath)) {

            int len;
            while ((len = gzis.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
        }

        return unzippedFilePath;
    }

    private String createTempFile(String prefix) throws IOException {
        File tempfile = File.createTempFile(prefix, ".txt");
        return tempfile.getAbsolutePath();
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