package com.marksandspencer.extractor.repository;




import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


/**
 * This class is the list of mongo queries that return DataIntegrityResult objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface DataIntegrityRepository extends MongoRepository<DataIntegrityResult, String> {

	DataIntegrityResult findBySourceTransactionId(String sourceTransactionId);
}
