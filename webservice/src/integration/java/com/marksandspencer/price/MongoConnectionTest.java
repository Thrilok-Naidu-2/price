package com.marksandspencer.price;

import com.marksandspencer.price.repository.PriceRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Created by b8605521 on 14/02/2017.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class MongoConnectionTest {

	@Resource
	private PriceRepository repo;

	@Test
	public void testConnection() {
		//TODO Not an ideal health check. Try to find a more robust way or consider removing the test.
		//Fails with Exception in case of broken connection, simply passes otherwise. Can be slow, due to timeouts, in case of broken connection.
		assertThat(repo.count(), greaterThanOrEqualTo(0L));
	}
}
