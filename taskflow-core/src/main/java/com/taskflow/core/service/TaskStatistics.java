package com.taskflow.core.service;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.Tag;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.service.progress.TaskProgressService;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Builds small reports (counts, averages, top lists) about a collection of tasks.
 * The class has no state of its own: every method just works with the tasks it gets passed.
 */
public class TaskStatistics {

    private final TaskProgressService progressService;
    private final DeadlineService deadlineService;

    public TaskStatistics(TaskProgressService progressService, DeadlineService deadlineService) {
        this.progressService = Objects.requireNonNull(progressService, "progressService must not be null");
        this.deadlineService = Objects.requireNonNull(deadlineService, "deadlineService must not be null");
    }

    /**
     * Number of tasks in each status. Statuses with no tasks are left out of the map.
     */
    public Map<Status, Long> countByStatus(Collection<? extends BaseTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        BaseTask::getStatus,
                        () -> new EnumMap<>(Status.class),
                        Collectors.counting()));
    }

    /**
     * Average progress (0.0 - 1.0) of the tasks of each skill.
     */
    public Map<Skill, Double> averageProgressBySkill(Collection<? extends BaseTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        BaseTask::getSkill,
                        Collectors.averagingDouble(progressService::progress)));
    }

    /**
     * Average progress of all tasks. Returns 0.0 if there are no tasks.
     */
    public double overallProgress(Collection<? extends BaseTask> tasks) {
        return tasks.stream()
                .mapToDouble(progressService::progress)
                .average()
                .orElse(0.0);
    }

    /**
     * Overdue tasks, oldest deadline first.
     */
    public List<BaseTask> overdue(Collection<? extends BaseTask> tasks, LocalDate today) {
        return tasks.stream()
                .filter(task -> deadlineService.isOverdue(task, today))
                .sorted(Comparator.comparing(BaseTask::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Sum of the remaining hours of all tasks.
     */
    public int totalRemainingHours(Collection<? extends BaseTask> tasks) {
        return tasks.stream()
                .mapToInt(progressService::estimateHours)
                .sum();
    }

    /**
     * Task titles grouped by task type.
     */
    public Map<TaskType, List<String>> titlesByType(Collection<? extends BaseTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        BaseTask::getType,
                        () -> new EnumMap<>(TaskType.class),
                        Collectors.mapping(BaseTask::getTitle, Collectors.toList())));
    }

    /**
     * The most used tags, most frequent first. Tags with the same count are sorted by name.
     */
    public List<Tag> topTags(Collection<? extends BaseTask> tasks, int limit) {
        Map<Tag, Long> countByTag = tasks.stream()
                .flatMap(task -> task.getTags().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        Comparator<Map.Entry<Tag, Long>> mostUsedFirst = Map.Entry.<Tag, Long>comparingByValue()
                .reversed()
                .thenComparing(entry -> entry.getKey().name());

        return countByTag.entrySet().stream()
                .sorted(mostUsedFirst)
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    /**
     * The skill with the lowest average progress, or empty if there are no tasks.
     */
    public Optional<Skill> weakestSkill(Collection<? extends BaseTask> tasks) {
        return averageProgressBySkill(tasks).entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }
}
