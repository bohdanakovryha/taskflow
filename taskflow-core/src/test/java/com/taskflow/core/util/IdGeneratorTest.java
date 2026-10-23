package com.taskflow.core.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class IdGeneratorTest {

    @BeforeEach
    void setUp() {
        IdGenerator.INSTANCE.resetTo(0);
    }

    @Test
    void nextId_returnsIncreasingIds() {
        assertEquals(1L, IdGenerator.INSTANCE.nextId());
        assertEquals(2L, IdGenerator.INSTANCE.nextId());
        assertEquals(2L, IdGenerator.INSTANCE.currentId());
    }

    @Test
    void instance_isAlwaysTheSameObject() {
        assertSame(IdGenerator.INSTANCE, IdGenerator.valueOf("INSTANCE"));
    }
}
