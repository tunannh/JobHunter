package com.atuan.JobHunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

}
