package com.taskflow.core.strategy;

import com.taskflow.core.algorithm.TaskComparators;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Skill;

import java.util.Comparator;
import java.util.Map;
import java.util.Objects;

// Tasks of the skill with the lowest progress first, then earliest deadline.
// Helps to balance learning across all skills.
public class WeakestSkillFirstStrategy implements PrioritizationStrategy {

    private final Map<Skill, Double> progressBySkill;

    // progressBySkill is the average progress per skill, e.g. from TaskStatistics.averageProgressBySkill.
    public WeakestSkillFirstStrategy(Map<Skill, Double> progressBySkill) {
        this.progressBySkill = Map.copyOf(Objects.requireNonNull(progressBySkill, "progressBySkill must not be null"));
    }

    @Override
    public String name() {
        return "weakest-skill";
    }

    @Override
    public Comparator<BaseTask> comparator() {
        return Comparator.comparing((BaseTask task) -> progressBySkill.getOrDefault(task.getSkill(), 0.0))
                .thenComparing(TaskComparators.BY_DUE_DATE)
                .thenComparing(TaskComparators.BY_ID);
    }
}
