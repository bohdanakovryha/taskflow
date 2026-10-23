package com.taskflow.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Starts the whole application on an in-memory H2 database.
// Fails if the Spring context or the Flyway migrations are broken.
@SpringBootTest
@ActiveProfiles("test")
class TaskflowApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
