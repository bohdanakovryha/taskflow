package com.taskflow;

import com.taskflow.board.KanbanBoard;
import com.taskflow.board.NextTaskPlanner;
import com.taskflow.command.CommandHistory;
import com.taskflow.command.MoveTaskCommand;
import com.taskflow.factory.TaskFactory;
import com.taskflow.factory.TaskSpecification;
import com.taskflow.model.BaseTask;
import com.taskflow.model.PracticeTask;
import com.taskflow.model.Priority;
import com.taskflow.model.Skill;
import com.taskflow.model.Status;
import com.taskflow.model.StudyTask;
import com.taskflow.model.TaskType;
import com.taskflow.repository.InMemoryRepository;
import com.taskflow.service.DeadlineService;
import com.taskflow.service.InMemoryTaskService;
import com.taskflow.service.TaskStatistics;
import com.taskflow.service.TaskStatusService;
import com.taskflow.service.TaskTagService;
import com.taskflow.service.progress.TaskProgressService;
import com.taskflow.strategy.DeadlineFirstStrategy;
import com.taskflow.strategy.PriorityFirstStrategy;
import com.taskflow.util.IdGenerator;
import com.taskflow.validation.TaskValidator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entry point of the TaskFlow REST API. Also prints a plain-Java console demo
 * of the core domain rules (tasks, Kanban board, planner, statistics) before
 * the Spring context starts.
 */
@SpringBootApplication
public class TaskFlowApplication {

    public static final String NAME = "TaskFlow";

    public static String greeting() {
        return NAME + " is up and running";
    }

    public static void main(String[] args) {
        runConsoleDemo();
        SpringApplication.run(TaskFlowApplication.class, args);
    }

    private static void runConsoleDemo() {
        System.out.println(greeting());
        System.out.println();

        TaskValidator validator = new TaskValidator();
        TaskProgressService progressService = new TaskProgressService();
        TaskStatistics statistics = new TaskStatistics(progressService, new DeadlineService());
        TaskFactory factory = new TaskFactory(IdGenerator.INSTANCE::nextId, new TaskTagService(), validator);
        InMemoryTaskService taskService = new InMemoryTaskService(new InMemoryRepository<>(), validator);

        Skill java = new Skill(1L, "Java Core");
        Skill spring = new Skill(2L, "Spring Boot");
        LocalDate today = LocalDate.now();

        BaseTask cleanCode = taskService.create(factory.create(
                TaskSpecification.builder(TaskType.STUDY, "Read Clean Code ch. 1-3", java)
                        .chapters(3)
                        .dueDate(today.plusDays(2))
                        .tag("book")
                        .build()));
        BaseTask repository = taskService.create(factory.create(
                TaskSpecification.builder(TaskType.PRACTICE, "Generic repository", java)
                        .checklistItem("Interface")
                        .checklistItem("Implementation")
                        .checklistItem("Tests")
                        .priority(Priority.HIGH)
                        .dueDate(today.minusDays(1))
                        .build()));
        BaseTask restApi = taskService.create(factory.create(
                TaskSpecification.builder(TaskType.PROJECT, "REST API", spring)
                        .storyPoints(5)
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
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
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
        long overallPercent = Math.round(statistics.overallProgress(tasks) * 100);
        System.out.println("Overall progress: " + overallPercent + "%");
        for (var entry : statistics.averageProgressBySkill(tasks).entrySet()) {
            long skillPercent = Math.round(entry.getValue() * 100);
            System.out.println("  " + entry.getKey().getName() + ": " + skillPercent + "%");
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
