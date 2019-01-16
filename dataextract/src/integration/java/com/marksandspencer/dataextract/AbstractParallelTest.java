package com.marksandspencer.dataextract;

import org.junit.After;
import org.junit.Before;
//import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
//import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        {"security.basic.enabled = false"})
@ActiveProfiles("integration")
//@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class AbstractParallelTest {

    protected abstract void setupTests();

    protected abstract void clearUpTestFixure();

    @Before
    public void setup() {
        setupTests();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }


}
