package com.taskflow.repository;

import com.taskflow.entity.TaskEntity;
import com.taskflow.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Query methods are derived from method names, e.g. findByStatusAndSkillId
 * becomes "... where t.status = ? and t.skill.id = ?".
 */
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByStatus(Status status);

    List<TaskEntity> findBySkillId(Long skillId);

    List<TaskEntity> findByStatusAndSkillId(Status status, Long skillId);

    List<TaskEntity> findByTagsName(String tagName);

    List<TaskEntity> findByDueDateBeforeAndStatusNot(LocalDate date, Status status);

    boolean existsBySkillId(Long skillId);

    @Override
    @EntityGraph(attributePaths = {"skill", "tags"})
    List<TaskEntity> findAll();

    @Query(value = "SELECT COUNT(*) FROM task WHERE due_date < CURRENT_DATE AND status <> 'DONE'",
            nativeQuery = true)
    long countOverdue();

    @Query("select count(c) from ChecklistItemEntity c where c.task.id = :taskId and c.done = true")
    long countDoneChecklistItems(@Param("taskId") Long taskId);
}
