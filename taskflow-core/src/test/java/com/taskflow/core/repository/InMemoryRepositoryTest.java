package com.taskflow.core.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRepositoryTest {

    /**
     * Small test-only type with a String id, just to show the repository works with any id type.
     */
    record Note(String id, String text) implements Identifiable<String> {
        @Override
        public String getId() {
            return id;
        }
    }

    private InMemoryRepository<Note, String> repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository<>();
    }

    @Test
    void save_thenFindById_returnsSavedObject() {
        Note note = new Note("a", "first");

        repository.save(note);

        assertEquals(note, repository.findById("a").orElseThrow());
        assertEquals(1, repository.count());
    }

    @Test
    void save_sameId_replacesObject() {
        repository.save(new Note("a", "old"));
        repository.save(new Note("a", "new"));

        assertEquals("new", repository.findById("a").orElseThrow().text());
        assertEquals(1, repository.count());
    }

    @Test
    void save_nullId_throws() {
        assertThrows(NullPointerException.class, () -> repository.save(new Note(null, "text")));
    }

    @Test
    void findById_missing_returnsEmpty() {
        assertTrue(repository.findById("missing").isEmpty());
    }

    @Test
    void findAll_keepsInsertionOrder() {
        repository.saveAll(List.of(new Note("b", "2"), new Note("a", "1"), new Note("c", "3")));

        List<String> ids = repository.findAll().stream().map(Note::id).toList();

        assertEquals(List.of("b", "a", "c"), ids);
    }

    @Test
    void findAll_withFilter_returnsMatchingOnly() {
        repository.saveAll(List.of(new Note("a", "java"), new Note("b", "spring"), new Note("c", "java core")));

        List<Note> javaNotes = repository.findAll(note -> note.text().contains("java"));

        assertEquals(2, javaNotes.size());
    }

    @Test
    void findAll_returnsReadOnlyList() {
        repository.save(new Note("a", "1"));
        List<Note> notes = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> notes.add(new Note("x", "hack")));
    }

    @Test
    void deleteById_existingAndMissing() {
        repository.save(new Note("a", "1"));

        assertTrue(repository.deleteById("a"));
        assertFalse(repository.deleteById("a"));
        assertFalse(repository.existsById("a"));
    }
}
