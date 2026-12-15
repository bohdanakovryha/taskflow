package com.taskflow.model;

import com.taskflow.repository.Identifiable;

/**
 * A skill groups related tasks together, e.g. "Java Core" or "Spring Boot".
 */
public class Skill implements Identifiable<Long> {

    private final Long id;
    private String name;
    private String description;

    public Skill(Long id, String name, String description) {
        if (id == null) {
            throw new NullPointerException("id must not be null");
        }
        if (name == null) {
            throw new NullPointerException("name must not be null");
        }
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Skill(Long id, String name) {
        this(id, name, null);
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null) {
            throw new NullPointerException("name must not be null");
        }
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Skill other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Skill{id=" + id + ", name='" + name + "'}";
    }
}
