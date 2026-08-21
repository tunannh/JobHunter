package com.atuan.JobHunter.controller.role;

import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Permission;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.repository.PermissionRepository;
import com.atuan.JobHunter.service.PermissionService;
import com.atuan.JobHunter.util.exceptionHandler.EmailAlreadyExistsException;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class PermissionController {
    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @PostMapping("/permissions")
    public ResponseEntity<Permission> postCreatePermission(@RequestBody @Valid @NonNull Permission permission) {

        if (permissionService.checkPermissionExists(permission)) {
            throw new IllegalArgumentException("Permission đã tồn tại");
        }

        permissionService.handleCreatePermission(permission);
        return ResponseEntity.status(HttpStatus.CREATED).body(permission);
    }

    @PutMapping("permissions/{id}")
    public ResponseEntity<Permission> putUpdatePermission(@PathVariable("id") Long id,
            @RequestBody @Valid @NonNull Permission permission) {
        if (this.permissionService.checkPermissionExists(permission)) {
            throw new EmailAlreadyExistsException("Permission đã tồn tại");
        }

        return ResponseEntity.ok(this.permissionService.handleUpdatePermission(permission, id));
    }

    @GetMapping("/permissions/{id}")
    public ResponseEntity<Permission> getPermission(@PathVariable("id") Long id) {
        return ResponseEntity.ok(this.permissionService.getPermissionById(id));
    }

    @GetMapping("/permissions")
    public ResponseEntity<ResPaginationDTO> getAllPermissions(@PageableDefault(size = 10, page = 5) Pageable pageable) {
        return ResponseEntity.ok(this.permissionService.getAllPermissions(pageable));
    }

    @DeleteMapping("/permissions/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable("id") Long id) {
        this.permissionService.handleDeletePermission(id);
        return ResponseEntity.noContent().build();
    }
}
