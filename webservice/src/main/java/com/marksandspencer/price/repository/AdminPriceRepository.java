package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.AdminPrice;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminPriceRepository extends PagingAndSortingRepository<AdminPrice, String> {

	AdminPrice findByProductId(final String productId);

}
