package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Data Extract Utils Test")
public class DataExtractUtilsTest {

    public static final String TEST_TEXT_1 = "[{test:11},{test:12}]";

    public static final String TEST_TEXT_2 = "[{test:21},{test:22}]";

    public static final String MERGED_TEST_TEXT = "[{test:11},{test:12},{test:21},{test:22}]";

    public static final String TEMP_UNZIP_FILE = "unzipFile";

    private DataExtractUtils dataExtractUtils;

    @BeforeEach
    public void setup() {
        dataExtractUtils = new DataExtractUtils("tempFilePrefix");
    }

    @Test
    @DisplayName("Create Json File")
    public void createJsonFile() throws IOException {
        final List<TestData> testData = asList(new TestData(1, "test1"), new TestData(2, "test2"));
        final String jsonFile = dataExtractUtils.createJsonFile(testData);
        final List<TestData> jsonFileContent = deserialize(jsonFile);
        assertEquals(testData, jsonFileContent);
        // cleanup
        new File(jsonFile).delete();
    }

    @Test
    @DisplayName("Merge Json Array Chunk Files")
    public void mergeJsonArrayChunkFiles() throws IOException {
        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        String tempfile2Path = createTempFileWithContent(TEST_TEXT_2);
        String mergedFilePath = dataExtractUtils.mergeJsonArrayChunkFiles(asList(tempfile1Path, tempfile2Path));
        assertFileContent(mergedFilePath, MERGED_TEST_TEXT);
        // cleanup
        new File(tempfile1Path).delete();
        new File(tempfile2Path).delete();
        new File(mergedFilePath).delete();
    }

    @Test
    @DisplayName("Merge Single Chunk")
    public void mergeSingleChunk() throws IOException {
        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        String mergedFilePath = dataExtractUtils.mergeJsonArrayChunkFiles(asList(tempfile1Path));
        assertFileContent(mergedFilePath, TEST_TEXT_1);
        // cleanup
        new File(tempfile1Path).delete();
        new File(mergedFilePath).delete();
    }

    @Test
    @DisplayName("Merge And Compress Json Array Chunk Files")
    public void mergeAndCompressJsonArrayChunkFiles() throws IOException {
        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        String tempfile2Path = createTempFileWithContent(TEST_TEXT_2);
        String mergedFilePath = dataExtractUtils.mergeJsonArrayChunkFiles(asList(tempfile1Path, tempfile2Path));
        String zippedFilePath = dataExtractUtils.compress(mergedFilePath);
        String unzippedFilePath = unZipFile(zippedFilePath);
        assertFileContent(unzippedFilePath, MERGED_TEST_TEXT);
        // cleanup
        cleanUp(mergedFilePath);
        cleanUp(zippedFilePath);
        cleanUp(unzippedFilePath);
    }

    private String unZipFile(String mergedFilePath) throws IOException {
        String unzippedFilePath = createTempFile(TEMP_UNZIP_FILE);
        byte[] buffer = new byte[1024];
        try (GZIPInputStream gzis = new GZIPInputStream(new FileInputStream(mergedFilePath));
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

    @Test
    @DisplayName("Merge Fails With Exception If File Does Not Exist")
    public void mergeFailsWithExceptionIfFileDoesNotExist() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> {
            String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
            new File(tempfile1Path).delete();
            dataExtractUtils.mergeJsonArrayChunkFiles(asList(tempfile1Path));
        });
    }

    @Test
    @Disabled //TODO: fails on concourse only. Difficult to investigate why (no proper access to the log files atm) and the test is not that significant to spend too much time on it. Would be good to investigate the reason later when have better access to infra, but not high prio.
    public void mergeFailsWithExceptionIfFileIsNotReadable() throws IOException {
        String tempfile1Path = createTempFileWithContent(TEST_TEXT_1);
        new File(tempfile1Path).setReadable(false);
        try {
            dataExtractUtils.mergeJsonArrayChunkFiles(asList(tempfile1Path));
            Assertions.fail("IllegalArgumentException expected");
        } catch (IllegalArgumentException exception) {
            new File(tempfile1Path).delete();
        }
    }

    private List<TestData> deserialize(final String jsonFile) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(jsonFile), new TypeReference<List<TestData>>() {
        });
    }

    private String createTempFileWithContent(String content) throws IOException {
        File tempfile = File.createTempFile("test_", ".txt");
        PrintWriter out = new PrintWriter(tempfile);
        out.println(content);
        out.flush();
        out.close();
        return tempfile.getAbsolutePath();
    }

    private void assertFileContent(String filePath, String expectedContent) throws IOException {
        byte[] encoded = Files.readAllBytes(Paths.get(filePath));
        String content = new String(encoded, "UTF-8");
        assertEquals(expectedContent, content);
    }

    private void cleanUp(String jsonFile) {
        new File(jsonFile).delete();
    }

    @DisplayName("Test Data")
    private static class TestData {

        private final int testDataNumber;

        private final String testDataText;

        @JsonCreator
        public TestData(@JsonProperty("testDataNumber") int testDataNumber, @JsonProperty("testDataText") String testDataText) {
            this.testDataNumber = testDataNumber;
            this.testDataText = testDataText;
        }

        public int getTestDataNumber() {
            return testDataNumber;
        }

        public String getTestDataText() {
            return testDataText;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final TestData testData = (TestData) o;
            return new EqualsBuilder().append(testDataNumber, testData.testDataNumber).append(testDataText, testData.testDataText).isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37).append(testDataNumber).append(testDataText).toHashCode();
        }
    }
}
