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

public class ExtractUtility {

    private final Log logger = LogFactory.getLog(getClass());

    private final String tempDir;

    private final String tempFileName;

    public ExtractUtility(String tempDir, String tempFileName) {
        this.tempFileName = tempFileName;
        this.tempDir = tempDir;
    }

    public <T> String createJsonFile(List<T> items) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        final File tempFile = new File(tempDir, tempFileName);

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
}
