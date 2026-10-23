package com.taskflow.api.repository;

import com.taskflow.api.dto.SkillProgressResponse;
import com.taskflow.api.entity.SkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Spring Data generates the implementation, including SQL for the derived query methods.
public interface SkillRepository extends JpaRepository<SkillEntity, Long> {

    Optional<SkillEntity> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    // Progress of every skill in one query. LEFT JOIN keeps skills without tasks (0 of 0).
    // The JPQL constructor expression creates DTOs directly, without loading entities.
    @Query("""
            select new com.taskflow.api.dto.SkillProgressResponse(
                s.id,
                s.name,
                count(t),
                coalesce(sum(case when t.status = com.taskflow.core.model.Status.DONE then 1L else 0L end), 0L))
            from SkillEntity s
            left join TaskEntity t on t.skill = s
            group by s.id, s.name
            order by s.name
            """)
    List<SkillProgressResponse> findProgressForAllSkills();

    @Query("""
            select new com.taskflow.api.dto.SkillProgressResponse(
                s.id,
                s.name,
                count(t),
                coalesce(sum(case when t.status = com.taskflow.core.model.Status.DONE then 1L else 0L end), 0L))
            from SkillEntity s
            left join TaskEntity t on t.skill = s
            where s.id = :skillId
            group by s.id, s.name
            """)
    Optional<SkillProgressResponse> findProgressForSkill(@Param("skillId") Long skillId);
}
