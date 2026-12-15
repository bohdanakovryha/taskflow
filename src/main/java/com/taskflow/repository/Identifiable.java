package com.taskflow.repository;

/**
 * Anything that has a unique id, so the repository knows how to store and find it.
 *
 * @param <ID> the type of the id (e.g. Long, String)
 */
public interface Identifiable<ID> {

    ID getId();
}
