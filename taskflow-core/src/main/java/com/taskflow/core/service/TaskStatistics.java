package com.taskflow.core.service;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.Tag;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.service.progress.TaskProgressService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

// Builds small reports (counts, averages, top lists) about a bunch of tasks.
// This class has no state of its own - every method just works with the tasks passed in.
public class TaskStatistics {

    private final TaskProgressService progressService;
    private final DeadlineService deadlineService;

    public TaskStatistics(TaskProgressService progressService, DeadlineService deadlineService) {
        this.progressService = Objects.requireNonNull(progressService, "progressService must not be null");
        this.deadlineService = Objects.requireNonNull(deadlineService, "deadlineService must not be null");
    }

    // How many tasks are in each status. Statuses with zero tasks are left out of the map.
    public Map<Status, Long> countByStatus(Collection<? extends BaseTask> tasks) {
        Map<Status, Long> result = new EnumMap<>(Status.class);
        for (BaseTask task : tasks) {
            result.merge(task.getStatus(), 1L, Long::sum);
        }
        return result;
    }

    // Average progress (0.0 - 1.0) of the tasks of each skill.
    public Map<Skill, Double> averageProgressBySkill(Collection<? extends BaseTask> tasks) {
        Map<Skill, Double> progressSum = new HashMap<>();
        Map<Skill, Integer> taskCount = new HashMap<>();

        for (BaseTask task : tasks) {
            Skill skill = task.getSkill();
            progressSum.merge(skill, progressService.progress(task), Double::sum);
            taskCount.merge(skill, 1, Integer::sum);
        }

        Map<Skill, Double> average = new HashMap<>();
        for (Map.Entry<Skill, Double> entry : progressSum.entrySet()) {
            Skill skill = entry.getKey();
            average.put(skill, entry.getValue() / taskCount.get(skill));
        }
        return average;
    }

    // Average progress of all tasks together. Returns 0.0 if there are no tasks.
    public double overallProgress(Collection<? extends BaseTask> tasks) {
        if (tasks.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (BaseTask task : tasks) {
            sum += progressService.progress(task);
        }
        return sum / tasks.size();
    }

    // Overdue tasks, oldest deadline first.
    public List<BaseTask> overdue(Collection<? extends BaseTask> tasks, LocalDate today) {
        List<BaseTask> result = new ArrayList<>();
        for (BaseTask task : tasks) {
            if (deadlineService.isOverdue(task, today)) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparing(BaseTask::getDueDate));
        return result;
    }

    // Sum of the remaining hours of all tasks.
    public int totalRemainingHours(Collection<? extends BaseTask> tasks) {
        int total = 0;
        for (BaseTask task : tasks) {
            total += progressService.estimateHours(task);
        }
        return total;
    }

    // Task titles grouped by task type.
    public Map<TaskType, List<String>> titlesByType(Collection<? extends BaseTask> tasks) {
        Map<TaskType, List<String>> result = new EnumMap<>(TaskType.class);
        for (BaseTask task : tasks) {
            result.computeIfAbsent(task.getType(), type -> new ArrayList<>()).add(task.getTitle());
        }
        return result;
    }

    // Most used tags first. Tags with the same count are sorted alphabetically.
    public List<Tag> topTags(Collection<? extends BaseTask> tasks, int limit) {
        Map<Tag, Long> countByTag = new HashMap<>();
        for (BaseTask task : tasks) {
            for (Tag tag : task.getTags()) {
                countByTag.merge(tag, 1L, Long::sum);
            }
        }

        List<Map.Entry<Tag, Long>> entries = new ArrayList<>(countByTag.entrySet());
        entries.sort(Comparator.<Map.Entry<Tag, Long>>comparingLong(Map.Entry::getValue).reversed()
                .thenComparing(entry -> entry.getKey().name()));

        List<Tag> result = new ArrayList<>();
        for (int i = 0; i < entries.size() && i < limit; i++) {
            result.add(entries.get(i).getKey());
        }
        return result;
    }

    // The skill with the lowest average progress, empty if there are no tasks.
    public Optional<Skill> weakestSkill(Collection<? extends BaseTask> tasks) {
        Map<Skill, Double> averageProgress = averageProgressBySkill(tasks);

        Skill weakest = null;
        double lowestProgress = Double.MAX_VALUE;
        for (Map.Entry<Skill, Double> entry : averageProgress.entrySet()) {
            if (entry.getValue() < lowestProgress) {
                lowestProgress = entry.getValue();
                weakest = entry.getKey();
            }
        }
        return Optional.ofNullable(weakest);
    }
}
