package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import static org.apache.commons.io.FileUtils.readFileToString;
import static org.apache.commons.io.FileUtils.writeStringToFile;
import static org.apache.commons.lang3.StringUtils.stripEnd;
import static org.apache.commons.lang3.StringUtils.stripStart;
import static org.springframework.util.Assert.notNull;

public class DataExtractUtils {

    private final Log logger = LogFactory.getLog(getClass());

    private static final String UTF_8 = "UTF-8";

    private static final boolean APPEND = true;

    private final String tempFilePrefix;

    public DataExtractUtils(final String tempFilePrefix) {
        this.tempFilePrefix = tempFilePrefix;
    }

    public <T> String createJsonFile(List<T> items) throws IOException {
        notNull(items, "List must not be NULL");

        ObjectMapper mapper = new ObjectMapper();

        File tempFile = File.createTempFile(tempFilePrefix, ".json");

        mapper.writeValue(tempFile, items);

        return tempFile.getAbsolutePath();
    }

    public void deleteFilesIgnoreError(Collection<String> files) {
        if (files == null) {
            return;
        }

        try {
            files.forEach(file -> new File(file).delete());
        } catch (Throwable throwable) {
            logger.warn("Error occurred while deleting files: " + files, throwable);
        }
    }

    public String mergeJsonArrayChunkFiles(List<String> chunkFilePaths) throws IOException {
        notNull(chunkFilePaths, "List must not be NULL");

        File fullExtractFile = File.createTempFile("products_all_", ".json");

        try {
            writeStringToFile(fullExtractFile, "[", UTF_8, APPEND);

            boolean first = true;
            for (String chunkFilePath : chunkFilePaths) {
                if (!first) {
                    writeStringToFile(fullExtractFile, ",", UTF_8, APPEND);
                }
                File chunkFile = validateAndGetFileFromPath(chunkFilePath);
                appendJsonArrayFileContent(chunkFile, fullExtractFile);
                first = false;
            }

            writeStringToFile(fullExtractFile, "]", UTF_8, APPEND);

        } catch (Throwable throwable) {
            try {
                fullExtractFile.delete();
            } catch (Throwable throwable1) {
                //nop
            }

            throw throwable;
        }

        return fullExtractFile.getAbsolutePath();
    }

    public String compress(String fullExtractFileUrl) throws IOException {

        File fullExtractFile = validateAndGetFileFromPath(fullExtractFileUrl);

        File zipFile = File.createTempFile(fullExtractFile.getName(), ".gz");

        try (
                FileOutputStream outputStream = new FileOutputStream(zipFile);
                GZIPOutputStream gzipOutputStream = new GZIPOutputStream(outputStream);
                InputStream inputStream = new FileInputStream(fullExtractFile)
        ) {
            byte[] buf = new byte[1024 * 4];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                gzipOutputStream.write(buf, 0, len);
            }

        } catch (Throwable throwable) {
            // If the json file was not found we end up in this catch
            try {
                zipFile.delete();
            } catch (Throwable throwable1) {
                logger.warn("Error whilst deleting zipped dataextract file. The file is being deleted because there was an error during the dataextraction process");
            }
            throw throwable;
        }

        return zipFile.getAbsolutePath();
    }

    private File validateAndGetFileFromPath(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("File '" + filePath + "' does not exist.");
        }

        if (!file.canRead()) {
            throw new IllegalArgumentException("File '" + filePath + "' is not readable.");
        }
        return file;
    }

    private void appendJsonArrayFileContent(File sourceFile, File destinationFile) throws IOException {

        String sourceFileContent = readFileToString(sourceFile, UTF_8);

        sourceFileContent = stripStart(sourceFileContent, "[");
        sourceFileContent = stripEnd(sourceFileContent, "\n]");

        writeStringToFile(destinationFile, sourceFileContent, UTF_8, APPEND);
    }

}
