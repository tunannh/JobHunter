package com.atuan.JobHunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {
    public User findByEmail(String email);

    public boolean existsByEmail(String email);
}
