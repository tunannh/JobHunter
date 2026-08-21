package com.atuan.JobHunter.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Permission;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.repository.PermissionRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class PermissionService {
    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public boolean checkPermissionExists(Permission permission) {
        return this.permissionRepository.existsByModuleAndApiPathAndMethod(
                permission.getModule(),
                permission.getApiPath(),
                permission.getMethod());
    }

    public Permission handleCreatePermission(@NonNull Permission permission) {
        return this.permissionRepository.save(permission);
    }

    public Permission handleUpdatePermission(Permission permission, Long id) {
        Permission existingPermission = this.getPermissionById(id);
        existingPermission.setName(permission.getName());
        existingPermission.setModule(permission.getModule());
        existingPermission.setApiPath(permission.getApiPath());
        existingPermission.setMethod(permission.getMethod());
        return this.permissionRepository.save(existingPermission);
    }

    public Permission getPermissionById(Long id) {
        return this.permissionRepository.findById(id)
                .orElseThrow(() -> new NotExistsException("Permission không tồn tại"));
    }

    public ResPaginationDTO getAllPermissions(Pageable pageable) {
        Page<Permission> permissionPage = this.permissionRepository.findAll(pageable);
        ResPaginationDTO resPaginationDTO = new ResPaginationDTO();
        ResPaginationDTO.Meta meta = new ResPaginationDTO.Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalPage(permissionPage.getTotalPages());
        meta.setTotalElements(permissionPage.getTotalElements());

        resPaginationDTO.setMeta(meta);
        resPaginationDTO.setResult(permissionPage.getContent());
        return resPaginationDTO;
    }

    public void handleDeletePermission(Long id) {
        Permission existingPermission = this.permissionRepository.findById(id).orElse(null);
        if (existingPermission == null) {
            return;
        }
        existingPermission.getRoles().forEach(role -> role.getPermissions().remove(existingPermission));
        this.permissionRepository.delete(existingPermission);
    }
}
