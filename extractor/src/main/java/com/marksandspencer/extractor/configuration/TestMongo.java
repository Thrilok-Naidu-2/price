package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.Days;
import com.marksandspencer.extractor.domain.Price;
import com.mongodb.MongoClient;
import org.springframework.cglib.core.Local;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by b8569616_Sachin_Shetty on 24/05/2017.
 */
public class TestMongo {

	public void testMethod() {
		final MongoOperations mongoOperations =
				new MongoTemplate(new MongoClient("127.0.0.1"), "regDB");
		mongoOperations.save(createPriceClass(), "test_test");

	}

	public static void main(final String args[]) {
		final TestMongo tm = new TestMongo();
		tm.testMethod();
	//	tm.createPriceClass();
	}

	public Price createPriceClass() {
		final Days day = new Days();
			day.setAmount(new BigDecimal(10));
			day.setDate(LocalDate.now().minus(10,ChronoUnit.DAYS));
		final Days day1 = new Days();
		day1.setAmount(new BigDecimal(15));
		day1.setDate(LocalDate.now().minus(8, ChronoUnit.DAYS));

		final Days day2 = new Days();
		day2.setAmount(new BigDecimal(25));
		day2.setDate(LocalDate.now().minus(5, ChronoUnit.DAYS));

		final List<Days> dayList = new ArrayList<>();

		dayList.add(day);
		dayList.add(day1);
		dayList.add(day2);

		final Price p = new Price();
		p.setDays(dayList);
		p.setArticleNo("100100");

		System.out.println("p"+p.toString());
		return p;

	}

	public void createNewPriceClass() {
		final long days = ChronoUnit.DAYS.between(LocalDate.now().plus(1, ChronoUnit.DAYS), LocalDate.now());
	}
}
