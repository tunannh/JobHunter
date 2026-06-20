package com.atuan.JobHunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

}
