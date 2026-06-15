package com.atuan.JobHunter.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.User;
import com.atuan.JobHunter.domain.dto.CreateUserDTO;
import com.atuan.JobHunter.domain.dto.FetchUserDTO;
import com.atuan.JobHunter.domain.dto.Meta;
import com.atuan.JobHunter.domain.dto.ResponsePaginationDTO;
import com.atuan.JobHunter.repository.UserRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User handleSaveUser(User user) {
        return this.userRepository.save(user);
    }

    public void handleDeleteUser(long id) {
        this.userRepository.deleteById(id);
    }

    public boolean isEmailExists(String email) {
        return this.userRepository.existsByEmail(email);
    }

    public User handleGetUserById(long id) {
        User user = this.userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new NotExistsException("User không tồn tại");
        }
        return user;
    }

    public ResponsePaginationDTO handleGetAllUsers(Pageable pageable) {
        Page<User> pageUser = this.userRepository.findAll(pageable);
        if (pageUser == null) {
            throw new NotExistsException("Không tìm thấy user");
        }
        Meta meta = new Meta();
        meta.setCurrentPage(pageUser.getNumber());
        meta.setLimit(pageUser.getSize());
        meta.setTotalPage(pageUser.getTotalPages());
        meta.setTotalElements(pageUser.getTotalElements());

        ResponsePaginationDTO reponse = new ResponsePaginationDTO();

        List<FetchUserDTO> result = pageUser.getContent().stream().map(user -> new FetchUserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getGender(),
                user.getAddress(),
                user.getCreatedAt(), user.getCreatedBy(), user.getUpdatedAt(), user.getUpdatedBy()))
                .collect(Collectors.toList());

        reponse.setMeta(meta);
        reponse.setResult(result);
        return reponse;
    }

    public User handleUpdateUser(User putUser, long id) {
        User userToUpdate = this.handleGetUserById(id);
        userToUpdate.setName(putUser.getName());
        userToUpdate.setAge(putUser.getAge());
        userToUpdate.setAddress(putUser.getAddress());
        userToUpdate.setGender(putUser.getGender());
        return this.userRepository.save(userToUpdate);
    }

    public User getUserByEmail(String email) {
        User user = this.userRepository.findByEmail(email);
        if (user == null) {
            throw new NotExistsException("Không tìm thấy user");
        }
        return user;
    }

    public User getUserByUserName(String email) {
        return this.userRepository.findByEmail(email);
    };

    public CreateUserDTO handleCreateUserDTO(User user) {
        CreateUserDTO userDTO = new CreateUserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setEmail(user.getEmail());
        userDTO.setAddress(user.getAddress());
        userDTO.setGender(user.getGender());
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setCreatedBy(user.getCreatedBy());
        return userDTO;
    }

    public FetchUserDTO fetchUserDTO(User user) {
        FetchUserDTO userDTO = new FetchUserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setEmail(user.getEmail());
        userDTO.setAddress(user.getAddress());
        userDTO.setGender(user.getGender());
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setCreatedBy(user.getCreatedBy());
        userDTO.setUpdatedAt(user.getUpdatedAt());
        userDTO.setUpdatedBy(user.getUpdatedBy());
        return userDTO;
    }

    public void updateRefreshToken(String token, String email) {
        User user = this.getUserByEmail(email);
        user.setRefreshToken(token);
        this.userRepository.save(user);
    }
}
