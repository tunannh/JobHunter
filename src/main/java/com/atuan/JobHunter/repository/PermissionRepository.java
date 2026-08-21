package com.atuan.JobHunter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    boolean existsByModuleAndApiPathAndMethod(String module, String apiPath, String method);

    List<Permission> findByIdIn(List<Long> ids);
}
