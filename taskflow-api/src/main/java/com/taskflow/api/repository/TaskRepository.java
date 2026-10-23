package com.taskflow.api.repository;

import com.taskflow.api.entity.TaskEntity;
import com.taskflow.core.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
