package com.taskflow.model;

/**
 * A dev task estimated in story points.
 */
public final class ProjectTask extends BaseTask {

    private final int storyPoints;

    public ProjectTask(Long id, String title, Skill skill, Priority priority, int storyPoints) {
        super(id, title, skill, priority);
        this.storyPoints = storyPoints;
    }

    @Override
    public TaskType getType() {
        return TaskType.PROJECT;
    }

    public int getStoryPoints() {
        return storyPoints;
    }
}
