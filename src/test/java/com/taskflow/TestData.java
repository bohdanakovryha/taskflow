package com.taskflow;

import com.taskflow.model.PracticeTask;
import com.taskflow.model.Priority;
import com.taskflow.model.ProjectTask;
import com.taskflow.model.Skill;
import com.taskflow.model.StudyTask;

// Shared test fixtures so every test does not build its own tasks from scratch.
public final class TestData {

    public static final Skill JAVA = new Skill(1L, "Java Core", "Collections, generics, streams");

    private TestData() {
    }

    public static StudyTask studyTask(long id, int totalChapters) {
        return new StudyTask(id, "Read Clean Code", JAVA, Priority.MEDIUM, totalChapters);
    }

    public static PracticeTask practiceTask(long id) {
        return new PracticeTask(id, "Implement repository", JAVA, Priority.HIGH);
    }

    public static ProjectTask projectTask(long id, int storyPoints) {
        return new ProjectTask(id, "Domain model", JAVA, Priority.HIGH, storyPoints);
    }
}
