package com.atuan.JobHunter.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Permission;
import com.atuan.JobHunter.domain.Role;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.repository.PermissionRepository;
import com.atuan.JobHunter.repository.RoleRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class RoleService {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public Role getRoleById(Long id) {
        return this.roleRepository.findById(id)
                .orElseThrow(() -> new NotExistsException("Role với id:" + id + " không tồn tại"));
    }

    public boolean checkRoleExists(String roleName) {
        return this.roleRepository.existsByName(roleName);
    }

    public boolean existsById(Long id) {
        return this.roleRepository.existsById(id);
    }

    public Role handleCreateRole(Role role) {
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            List<Long> permissionIds = role.getPermissions().stream().map(permission -> permission.getId())
                    .collect(Collectors.toList());
            List<Permission> permissions = this.permissionRepository.findByIdIn(permissionIds);
            role.setPermissions(permissions);
        }
        return this.roleRepository.save(role);
    }

    public Role handleUpdateRole(Role role, Long id) {
        Role existingRole = this.getRoleById(id);
        existingRole.setName(role.getName());
        existingRole.setDescription(role.getDescription());
        existingRole.setActive(role.isActive());
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            List<Long> permissionIds = role.getPermissions().stream().map(p -> p.getId()).toList();
            List<Permission> permissions = this.permissionRepository.findByIdIn(permissionIds);
            existingRole.setPermissions(permissions);
        }
        return this.roleRepository.save(existingRole);
    }

    public ResPaginationDTO getAllroles(Pageable pageable) {
        Page<Role> rolePage = this.roleRepository.findAll(pageable);
        List<Role> roles = rolePage.getContent();
        ResPaginationDTO resPaginationDTO = new ResPaginationDTO();
        resPaginationDTO.setResult(roles);
        ResPaginationDTO.Meta meta = new ResPaginationDTO.Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalPage(rolePage.getTotalPages());
        meta.setTotalElements(rolePage.getTotalElements());
        resPaginationDTO.setMeta(meta);
        return resPaginationDTO;
    }

    public void handleDeleteRole(Long id) {
        this.roleRepository.deleteById(id);
    }
}
