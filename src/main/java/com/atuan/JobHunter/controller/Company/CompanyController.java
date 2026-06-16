package com.atuan.JobHunter.controller.Company;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Company;
import com.atuan.JobHunter.domain.response.ResponsePaginationDTO;
import com.atuan.JobHunter.service.CompanyService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping("/companies")
    public ResponseEntity<Company> createCompany(@Valid @RequestBody Company company) {
        Company createdCompany = this.companyService.createCompany(company);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCompany);
    }

    @GetMapping("/companies")
    public ResponseEntity<ResponsePaginationDTO> fetchAllCompany(Pageable pageable) {

        ResponsePaginationDTO response = this.companyService.getAllCompany(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<Company> fetchCompanyById(@PathVariable("id") long id) {
        Company company = this.companyService.getCompanyById(id);
        return ResponseEntity.ok(company);
    }

    @PutMapping("companies/{id}")
    public ResponseEntity<Company> fetchUpdateCompany(@PathVariable("id") long id,
            @RequestBody @Valid Company putCompany) {
        Company updatedCompany = this.companyService.updateCompany(putCompany, id);
        return ResponseEntity.ok(updatedCompany);
    }

    @DeleteMapping("companies/{id}")
    public ResponseEntity<Void> fetchDeleteCompany(@PathVariable("id") long id) {
        this.companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}
