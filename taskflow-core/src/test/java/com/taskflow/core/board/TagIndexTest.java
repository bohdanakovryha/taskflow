package com.taskflow.core.board;

import com.taskflow.core.TestData;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TagIndexTest {

    private static final Tag JAVA = new Tag("java");
    private static final Tag SPRING = new Tag("spring");
    private static final Tag TESTS = new Tag("tests");

    private TagIndex index;
    private PracticeTask first;
    private PracticeTask second;

    @BeforeEach
    void setUp() {
        index = new TagIndex();
        first = TestData.practiceTask(1L);
        first.setTags(Set.of(JAVA, TESTS));
        second = TestData.practiceTask(2L);
        second.setTags(Set.of(JAVA, SPRING));
        index.add(first);
        index.add(second);
    }

    @Test
    void findTaskIds_returnsTasksWithTag() {
        assertEquals(Set.of(1L, 2L), index.findTaskIds(JAVA));
        assertEquals(Set.of(2L), index.findTaskIds(SPRING));
        assertTrue(index.findTaskIds(new Tag("unknown")).isEmpty());
    }

    @Test
    void findTaskIdsWithAllTags_intersectsSets() {
        assertEquals(Set.of(1L), index.findTaskIdsWithAllTags(List.of(JAVA, TESTS)));
        assertTrue(index.findTaskIdsWithAllTags(List.of(SPRING, TESTS)).isEmpty());
        assertTrue(index.findTaskIdsWithAllTags(List.of()).isEmpty());
    }

    @Test
    void remove_dropsEmptyTags() {
        index.remove(first);

        assertEquals(Set.of(2L), index.findTaskIds(JAVA));
        assertEquals(Set.of(JAVA, SPRING), index.allTags());
    }
}
