package com.atuan.JobHunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    boolean existsByName(String name);
}
