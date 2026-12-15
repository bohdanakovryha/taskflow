package com.taskflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Starts the whole application on an in-memory H2 database.
// Fails if the Spring context or the Flyway migrations are broken.
@SpringBootTest
@ActiveProfiles("test")
class TaskFlowApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void greetingContainsProjectName() {
        assertTrue(TaskFlowApplication.greeting().contains("TaskFlow"));
    }
}
