package com.atuan.JobHunter.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.User;
import com.atuan.JobHunter.domain.response.ResCreateUserDTO;
import com.atuan.JobHunter.domain.response.ResFetchUserDTO;
import com.atuan.JobHunter.domain.response.ResponsePaginationDTO;
import com.atuan.JobHunter.service.UserService;
import com.atuan.JobHunter.util.annotation.ApiMessage;
import com.atuan.JobHunter.util.exceptionHandler.EmailAlreadyExistsException;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PutMapping;

@RestController
public class UserController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/users")
    @ApiMessage("Tạo mới người dùng thành công")
    public ResponseEntity<ResCreateUserDTO> createUser(@Valid @RequestBody User newUser) {
        if (this.userService.isEmailExists(newUser.getEmail())) {
            throw new EmailAlreadyExistsException("Email đã tồn tại");
        }
        newUser.setPassword(this.passwordEncoder.encode(newUser.getPassword()));

        User savedUser = this.userService.handleSaveUser(newUser);
        ResCreateUserDTO createUserDTO = this.userService.handleCreateUserDTO(savedUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(createUserDTO);
    }

    @DeleteMapping("/users/{id}")
    @ApiMessage("Xóa người dùng thành công")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") long id) {
        this.userService.handleDeleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{id}")
    @ApiMessage("Lấy user theo Id")
    public ResponseEntity<ResFetchUserDTO> getUserById(@PathVariable("id") long id) {
        User user = this.userService.handleGetUserById(id);
        ResFetchUserDTO userDTO = this.userService.fetchUserDTO(user);
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/users")
    @ApiMessage("Lấy tất cả user")
    public ResponseEntity<ResponsePaginationDTO> getAllUsers(
            @RequestParam(value = "current", defaultValue = "1") String currentParam,
            @RequestParam(value = "pageSize", defaultValue = "10") String pageSizeParam,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "ASC") String sortDir) {
        int current = Integer.parseInt(currentParam);
        int pageSize = Integer.parseInt(pageSizeParam);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(Sort.Direction.ASC, sortBy)
                : Sort.by(Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(current - 1, pageSize, sort);
        ResponsePaginationDTO users = this.userService.handleGetAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}")
    @ApiMessage("Cập nhật user thành công")
    public ResponseEntity<ResFetchUserDTO> putMethodName(@RequestBody User updatedUser, @PathVariable("id") long id) {
        User userUpdated = this.userService.handleUpdateUser(updatedUser, id);
        return ResponseEntity.ok(this.userService.fetchUserDTO(userUpdated));
    }
}
