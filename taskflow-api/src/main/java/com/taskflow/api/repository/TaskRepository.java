package com.taskflow.api.repository;

import com.taskflow.api.entity.TaskEntity;
import com.taskflow.core.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

// Query methods are derived from method names, e.g. findByStatusAndSkillId
// becomes "... where t.status = ? and t.skill.id = ?".
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByStatus(Status status);

    List<TaskEntity> findBySkillId(Long skillId);

    List<TaskEntity> findByStatusAndSkillId(Status status, Long skillId);

    List<TaskEntity> findByTagsName(String tagName);

    List<TaskEntity> findByDueDateBeforeAndStatusNot(LocalDate date, Status status);

    boolean existsBySkillId(Long skillId);

    // Loads tasks together with their skill and tags in one query.
    // Without the entity graph, reading the skill and tags of N tasks would send N extra queries (the N+1 problem).
    @Override
    @EntityGraph(attributePaths = {"skill", "tags"})
    List<TaskEntity> findAll();

    // Native SQL query: written in the database dialect and works with table and column names,
    // not with entity and field names as JPQL does.
    @Query(value = "SELECT COUNT(*) FROM task WHERE due_date < CURRENT_DATE AND status <> 'DONE'",
            nativeQuery = true)
    long countOverdue();

    // JPQL query over entities: number of completed checklist items of a task.
    @Query("select count(c) from ChecklistItemEntity c where c.task.id = :taskId and c.done = true")
    long countDoneChecklistItems(@Param("taskId") Long taskId);
}
