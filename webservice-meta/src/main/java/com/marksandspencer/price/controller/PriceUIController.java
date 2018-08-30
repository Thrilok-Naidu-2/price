package com.marksandspencer.price.controller;


import com.marksandspencer.price.exception.ValidationException;

import com.marksandspencer.utils.domain.UiTabData;
import com.marksandspencer.utils.raml.RamlParser;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/meta", produces = {APPLICATION_JSON_VALUE})
public class PriceUIController {

    private final String ramlFolderPath = "contract/raml/api.raml";

    private final String exampleFolderPath = "contract/raml/responses/";


    @RequestMapping(value = "/gettabdata", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<List<UiTabData>> getStreamingFile() {
        List<UiTabData> uiDataList = new ArrayList<>();
        InputStream path1 = this.getClass().getClassLoader().getResourceAsStream(ramlFolderPath);
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(path1));
            StringBuilder sb = new StringBuilder();
            List<String> allLines1 = new ArrayList<String>();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
                allLines1.add(line);
            }
            uiDataList = RamlParser.getRmlparser(allLines1);
        } catch (IOException e) {
            throw new ValidationException("Unable to read file contents: " + e.getMessage());
        } catch (Exception e) {
            throw new ValidationException("Error while processing: " + e.getMessage());
        }
        return new ResponseEntity<>(uiDataList, HttpStatus.OK);
    }
}
