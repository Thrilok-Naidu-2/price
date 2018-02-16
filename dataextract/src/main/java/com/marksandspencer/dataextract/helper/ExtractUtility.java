package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ExtractUtility {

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
}
