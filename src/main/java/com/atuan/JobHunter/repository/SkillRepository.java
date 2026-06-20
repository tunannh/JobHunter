package com.atuan.JobHunter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    boolean existsByName(String name);

    List<Skill> findByIdIn(List<Long> listId);
}
