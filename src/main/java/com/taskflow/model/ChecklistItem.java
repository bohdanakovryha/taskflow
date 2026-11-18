package com.taskflow.model;

/**
 * One step inside a practice task checklist, e.g. "write unit tests".
 * text - what the step is about
 * done - true if the step is already finished
 */
public record ChecklistItem(String text, boolean done) {
}
