package com.marksandspencer.dataextract;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = { "security.basic.enabled = false" })
@ActiveProfiles("integration")
@DisplayName("Abstract Parallel Test")
public abstract class AbstractParallelTest {

    protected abstract void setupTests();

    protected abstract void clearUpTestFixure();

    @BeforeEach
    public void setup() {
        setupTests();
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }
}
