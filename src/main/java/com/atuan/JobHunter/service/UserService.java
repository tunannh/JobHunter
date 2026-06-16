package com.atuan.JobHunter.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Company;
import com.atuan.JobHunter.domain.User;
import com.atuan.JobHunter.domain.response.ResCreateUserDTO;
import com.atuan.JobHunter.domain.response.ResFetchUserDTO;
import com.atuan.JobHunter.domain.response.ResCompanyForUser;
import com.atuan.JobHunter.domain.response.ResponsePaginationDTO;
import com.atuan.JobHunter.repository.UserRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CompanyService companyService;

    public UserService(UserRepository userRepository, CompanyService companyService) {
        this.companyService = companyService;
        this.userRepository = userRepository;
    }

    public User handleSaveUser(User user) {
        if (user.getCompany() != null) {
            Company company = this.companyService.getCompanyById(user.getCompany().getId());
            user.setCompany(company);
        }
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
        ResponsePaginationDTO response = new ResponsePaginationDTO();
        ResponsePaginationDTO.Meta meta = response.new Meta();
        meta.setCurrentPage(pageUser.getNumber());
        meta.setLimit(pageUser.getSize());
        meta.setTotalPage(pageUser.getTotalPages());
        meta.setTotalElements(pageUser.getTotalElements());

        List<ResFetchUserDTO> result = new ArrayList<>();
        for (User user : pageUser.getContent()) {
            ResCompanyForUser resCompanyForUser = new ResCompanyForUser();
            if (user.getCompany() != null) {
                resCompanyForUser.setId(user.getCompany().getId());
                resCompanyForUser.setName(user.getCompany().getName());
            } else {
                resCompanyForUser = null;
            }
            ResFetchUserDTO fetchUserDTO = new ResFetchUserDTO(user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getAge(),
                    user.getGender(),
                    user.getAddress(),
                    user.getCreatedAt(), user.getCreatedBy(), user.getUpdatedAt(), user.getUpdatedBy(),
                    resCompanyForUser);
            result.add(fetchUserDTO);
        }

        response.setMeta(meta);
        response.setResult(result);
        return response;
    }

    public User handleUpdateUser(User putUser, long id) {
        User userToUpdate = this.handleGetUserById(id);
        userToUpdate.setName(putUser.getName());
        userToUpdate.setAge(putUser.getAge());
        userToUpdate.setAddress(putUser.getAddress());
        userToUpdate.setGender(putUser.getGender());
        if (putUser.getCompany() != null) {
            Company company = this.companyService.getCompanyById(putUser.getCompany().getId());
            userToUpdate.setCompany(company);
        }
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

    public ResCreateUserDTO handleCreateUserDTO(User user) {
        ResCreateUserDTO userDTO = new ResCreateUserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setEmail(user.getEmail());
        userDTO.setAddress(user.getAddress());
        userDTO.setGender(user.getGender());
        userDTO.setAge(user.getAge());
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setCreatedBy(user.getCreatedBy());
        if (user.getCompany() != null) {
            Company company = this.companyService.getCompanyById(user.getCompany().getId());
            ResCompanyForUser companyForUser = new ResCompanyForUser();
            companyForUser.setId(company.getId());
            companyForUser.setName(company.getName());
            userDTO.setCompany(companyForUser);
        }
        return userDTO;
    }

    public ResFetchUserDTO fetchUserDTO(User user) {
        ResFetchUserDTO userDTO = new ResFetchUserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setEmail(user.getEmail());
        userDTO.setAddress(user.getAddress());
        userDTO.setGender(user.getGender());
        userDTO.setAge(user.getAge());
        userDTO.setCreatedAt(user.getCreatedAt());
        userDTO.setCreatedBy(user.getCreatedBy());
        userDTO.setUpdatedAt(user.getUpdatedAt());
        userDTO.setUpdatedBy(user.getUpdatedBy());
        if (user.getCompany() != null) {
            ResCompanyForUser companyForUser = new ResCompanyForUser();
            companyForUser.setId(user.getCompany().getId());
            companyForUser.setName(user.getCompany().getName());
            userDTO.setCompany(companyForUser);
        }
        return userDTO;
    }

    public void updateRefreshToken(String token, String email) {
        User user = this.getUserByEmail(email);
        user.setRefreshToken(token);
        this.userRepository.save(user);
    }
}
