package com.marksandspencer.stacktest.helper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.fail;

/*
 * Utility file for all common Json function
 */
public class JsonUtil {

    private JsonUtil() {}

    public static JsonNode getJsonFromHttpResponse(final HttpResponse response) throws IOException {
        final String resultString = getStringFromHttpResponse(response);
        return getJsonNodeFromString(resultString);
    }

    private static String getStringFromHttpResponse(final HttpResponse httpResponse) throws IOException {
        final HttpEntity entity = httpResponse.getEntity();
        String result = null;
        if (entity != null) {
            final InputStream inputstream = entity.getContent();
            result = convertStreamToString(inputstream);
            inputstream.close();
        }
        return result;
    }

    private static String convertStreamToString(final InputStream inputStream) {
        final BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        final StringBuilder stringBuilder = new StringBuilder();
        String line = null;
        try {
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return stringBuilder.toString();
    }

    public static JsonNode getJsonTreeFromUri(final URL url) {
        final ObjectMapper objectMapper = new ObjectMapper();
        JsonNode nodeTree = null;
        try {
            nodeTree = objectMapper.readTree(url);
        } catch (IOException e) {
            e.printStackTrace();
            fail();
        }
        return nodeTree;
    }

    public static JsonNode getJsonNodeFromString(final String jsonString) {
        final ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = null;
        try {
            jsonNode = mapper.readTree(jsonString);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return jsonNode;
    }
}
