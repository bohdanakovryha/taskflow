package com.taskflow.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Application-wide sequence of task ids.
 * An enum with a single constant is created exactly once by the JVM and is thread-safe,
 * so it works well as a singleton. AtomicLong keeps nextId() safe from several threads.
 * Usage: new TaskFactory(IdGenerator.INSTANCE::nextId, ...)
 */
public enum IdGenerator {
    INSTANCE;

    private final AtomicLong counter = new AtomicLong();

    public long nextId() {
        return counter.incrementAndGet();
    }

    // The last id that was handed out, or 0 if none yet.
    public long currentId() {
        return counter.get();
    }

    // Restarts the sequence. Package-private: only tests in this package may call it.
    void resetTo(long value) {
        counter.set(value);
    }
}
