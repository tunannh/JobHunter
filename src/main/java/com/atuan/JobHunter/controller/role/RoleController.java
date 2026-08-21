package com.atuan.JobHunter.controller.role;

import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Role;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.service.RoleService;
import com.atuan.JobHunter.util.exceptionHandler.EmailAlreadyExistsException;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("/roles")
    public ResponseEntity<Role> postCreateRole(@RequestBody @Valid Role role) {
        if (this.roleService.checkRoleExists(role.getName())) {
            throw new EmailAlreadyExistsException("Role đã tồn tại");
        }
        return ResponseEntity.status(201).body(this.roleService.handleCreateRole(role));
    }

    @PutMapping("roles/{id}")
    public ResponseEntity<Role> putUpdateRole(@PathVariable long id, @RequestBody @Valid Role role) {
        return ResponseEntity.status(200).body(this.roleService.handleUpdateRole(role, id));
    }

    @GetMapping("/roles/{id}")
    public ResponseEntity<Role> getRole(@PathVariable Long id) {
        return ResponseEntity.status(200).body(this.roleService.getRoleById(id));
    }

    @GetMapping("/roles")
    public ResponseEntity<ResPaginationDTO> getAllRoles(Pageable pageable) {
        return ResponseEntity.status(200).body(this.roleService.getAllroles(pageable));
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable("id") Long id) {
        this.roleService.handleDeleteRole(id);
        return ResponseEntity.noContent().build();
    }

}
