package com.taskflow.dto;

/**
 * Progress of one skill: how many of its tasks are done.
 */
public record SkillProgressResponse(Long skillId, String skillName, Long totalTasks, Long doneTasks, int percent) {

    public SkillProgressResponse(Long skillId, String skillName, Long totalTasks, Long doneTasks) {
        this(skillId, skillName, totalTasks, doneTasks,
                totalTasks == 0 ? 0 : (int) (doneTasks * 100 / totalTasks));
    }
}
