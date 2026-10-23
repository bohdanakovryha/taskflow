package com.taskflow.api.repository;

import com.taskflow.api.entity.SkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Spring Data generates the implementation, including SQL for the derived query methods.
public interface SkillRepository extends JpaRepository<SkillEntity, Long> {

    Optional<SkillEntity> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
