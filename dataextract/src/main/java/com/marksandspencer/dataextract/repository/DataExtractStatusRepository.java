package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataExtractStatusRepository extends MongoRepository<DataExtractStatus, String> {

    DataExtractStatus findByExtractName(String extractName);

    DataExtractStatus findByExtractNameAndExtractStatus(String extractName, ExtractStatus extractStatus);

    DataExtractStatus findByExtractNameAndExtractUrl(String extractName , String extractUrl);
}
