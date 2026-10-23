package com.taskflow.core;

import com.taskflow.core.board.KanbanBoard;
import com.taskflow.core.board.NextTaskPlanner;
import com.taskflow.core.command.CommandHistory;
import com.taskflow.core.command.MoveTaskCommand;
import com.taskflow.core.factory.TaskFactory;
import com.taskflow.core.factory.TaskSpec;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Skill;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.StudyTask;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.repository.InMemoryRepository;
import com.taskflow.core.service.DeadlineService;
import com.taskflow.core.service.TaskService;
import com.taskflow.core.service.TaskStatistics;
import com.taskflow.core.service.TaskStatusService;
import com.taskflow.core.service.TaskTagService;
import com.taskflow.core.service.progress.TaskProgressService;
import com.taskflow.core.strategy.DeadlineFirstStrategy;
import com.taskflow.core.strategy.PriorityFirstStrategy;
import com.taskflow.core.util.IdGenerator;
import com.taskflow.core.validation.TaskValidator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Console demo of TaskFlow Core: creates tasks for two skills and prints
// the Kanban board, the next tasks by two strategies and the progress report.
public class TaskFlowApp {

    public static final String NAME = "TaskFlow";

    public static String greeting() {
        return NAME + " is up and running";
    }

    public static void main(String[] args) {
        System.out.println(greeting());
        System.out.println();

        TaskValidator validator = new TaskValidator();
        TaskProgressService progressService = new TaskProgressService();
        TaskStatistics statistics = new TaskStatistics(progressService, new DeadlineService());
        TaskFactory factory = new TaskFactory(IdGenerator.INSTANCE::nextId, new TaskTagService(), validator);
        TaskService taskService = new TaskService(new InMemoryRepository<>(), validator);

        Skill java = new Skill(1L, "Java Core");
        Skill spring = new Skill(2L, "Spring Boot");
        LocalDate today = LocalDate.now();

        BaseTask cleanCode = taskService.create(factory.create(
                TaskSpec.builder(TaskType.STUDY, "Read Clean Code ch. 1-3", java)
                        .chapters(3)
                        .dueDate(today.plusDays(2))
                        .tag("book")
                        .build()));
        BaseTask repository = taskService.create(factory.create(
                TaskSpec.builder(TaskType.PRACTICE, "Generic repository", java)
                        .checklistItem("Interface")
                        .checklistItem("Implementation")
                        .checklistItem("Tests")
                        .priority(Priority.HIGH)
                        .dueDate(today.minusDays(1))
                        .build()));
        BaseTask restApi = taskService.create(factory.create(
                TaskSpec.builder(TaskType.PROJECT, "REST API", spring)
                        .jira("TF-12", 5)
                        .priority(Priority.CRITICAL)
                        .dueDate(today.plusDays(5))
                        .build()));

        progressService.readChapter((StudyTask) cleanCode);
        progressService.completeChecklistItem((PracticeTask) repository, 0);

        KanbanBoard board = new KanbanBoard(new TaskStatusService());
        for (BaseTask task : taskService.findAll()) {
            board.add(task);
        }
        CommandHistory history = new CommandHistory();
        history.execute(new MoveTaskCommand(board, repository, Status.IN_PROGRESS));
        history.execute(new MoveTaskCommand(board, restApi, Status.IN_PROGRESS));
        history.undo();

        System.out.println("Board:");
        for (var entry : board.sizes().entrySet()) {
            System.out.printf("  %-12s %d%n", entry.getKey(), entry.getValue());
        }
        System.out.println("Last action: " + history.history().get(0));
        System.out.println();

        NextTaskPlanner planner = new NextTaskPlanner(new DeadlineFirstStrategy());
        planner.addAll(taskService.findAll());
        System.out.println("Next by deadline: " + titles(planner.peekTop(3)));
        planner.changeStrategy(new PriorityFirstStrategy());
        System.out.println("Next by priority: " + titles(planner.peekTop(3)));
        System.out.println();

        List<BaseTask> tasks = taskService.findAll();
        System.out.printf("Overall progress: %.0f%%%n", statistics.overallProgress(tasks) * 100);
        for (var entry : statistics.averageProgressBySkill(tasks).entrySet()) {
            System.out.printf("  %-12s %.0f%%%n", entry.getKey().getName(), entry.getValue() * 100);
        }
        System.out.println("Overdue: " + titles(statistics.overdue(tasks, today)));
        System.out.println("Remaining hours: " + statistics.totalRemainingHours(tasks));
        statistics.weakestSkill(tasks).ifPresent(skill -> System.out.println("Focus on: " + skill.getName()));
    }

    private static List<String> titles(List<BaseTask> tasks) {
        List<String> titles = new ArrayList<>();
        for (BaseTask task : tasks) {
            titles.add(task.getTitle());
        }
        return titles;
    }
}
