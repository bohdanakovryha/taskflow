package com.taskflow.repository;

import com.taskflow.entity.SkillEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SkillRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private SkillRepository skillRepository;

    @BeforeEach
    void setUp() {
        em.persist(new SkillEntity("Java Core", null));
    }

    @Test
    void findByNameIgnoreCase_matchesAnyCase() {
        assertTrue(skillRepository.findByNameIgnoreCase("JAVA CORE").isPresent());
        assertTrue(skillRepository.findByNameIgnoreCase("Missing").isEmpty());
    }

    @Test
    void existsByNameIgnoreCase_matchesAnyCase() {
        assertTrue(skillRepository.existsByNameIgnoreCase("java core"));
        assertFalse(skillRepository.existsByNameIgnoreCase("Missing"));
    }
}
