package com.atuan.JobHunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.atuan.JobHunter.domain.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

}
