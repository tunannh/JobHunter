package com.atuan.JobHunter.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Company;
import com.atuan.JobHunter.domain.response.ResponsePaginationDTO;
import com.atuan.JobHunter.repository.CompanyRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company createCompany(Company company) {
        this.companyRepository.save(company);
        return company;
    }

    public ResponsePaginationDTO getAllCompany(Pageable pageable) {
        Page<Company> pageCompany = this.companyRepository.findAll(pageable);
        ResponsePaginationDTO response = new ResponsePaginationDTO();
        ResponsePaginationDTO.Meta meta = response.new Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalPage(pageCompany.getTotalPages());
        meta.setTotalElements(pageCompany.getTotalElements());

        response.setMeta(meta);
        response.setResult(pageCompany.getContent());

        return response;
    }

    public Company getCompanyById(long id) {
        Optional<Company> optional = this.companyRepository.findById(id);
        if (optional.isPresent()) {
            return optional.get();
        } else
            throw new NotExistsException("Company không tồn tại");
    }

    public Company updateCompany(Company company, long id) {
        Company currentCompany = this.getCompanyById(id);

        if (currentCompany == null) {
            return null;
        }

        currentCompany.setName(company.getName());
        currentCompany.setAddress(company.getAddress());
        currentCompany.setDescription(company.getDescription());
        currentCompany.setLogo(company.getLogo());

        return this.companyRepository.save(currentCompany);
    }

    public void deleteCompany(long id) {
        this.companyRepository.deleteById(id);
    }
}
