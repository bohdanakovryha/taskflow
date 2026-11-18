package com.taskflow.repository;

/**
 * Anything that has a unique id, so the repository knows how to store and find it.
 */
public interface Identifiable<ID> {

    ID getId();
}
