package com.taskflow.model;

/**
 * A learning task split into chapters, e.g. reading a book or going through docs.
 */
public final class StudyTask extends BaseTask {

    private final int totalChapters;
    private int chaptersRead;
    private String source;

    public StudyTask(Long id, String title, Skill skill, Priority priority, int totalChapters) {
        super(id, title, skill, priority);
        this.totalChapters = totalChapters;
    }

    @Override
    public TaskType getType() {
        return TaskType.STUDY;
    }

    public int getTotalChapters() {
        return totalChapters;
    }

    public int getChaptersRead() {
        return chaptersRead;
    }

    public void setChaptersRead(int chaptersRead) {
        this.chaptersRead = chaptersRead;
    }

    // Where this task is studied from, e.g. a book title or a link to docs.
    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
