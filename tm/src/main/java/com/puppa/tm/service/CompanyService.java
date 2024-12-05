package com.puppa.tm.service;

import com.puppa.tm.entity.Company;
import com.puppa.tm.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    @Autowired
    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    // Retrieve all non-deleted companies
    public List<Company> getAllCompanies() {
        return companyRepository.findByIsDeletedFalse();
    }

    // Retrieve a single non-deleted company by ID
    public Optional<Company> getCompanyById(final Long id) {
        return companyRepository.findByIdAndIsDeletedFalse(id);
    }

    public Company createCompany(final Company company) {
        return companyRepository.save(company);
    }

    public Company updateCompany(final Long id, final Company companyDetails) {
        return companyRepository.findById(id)
                .map(company -> {
                    company.setName(companyDetails.getName());
                    company.setAddress(companyDetails.getAddress());
                    company.setEmail(companyDetails.getEmail());
                    company.setPhone(companyDetails.getPhone());
                    company.setIsDeleted(false);
                    return companyRepository.save(company);
                }).orElseThrow(() -> new RuntimeException("Company not found with id " + id));
    }

    public Company deleteCompany(final Long id) {
        return companyRepository.findById(id)
                .map(company -> {
                    company.setIsDeleted(true);
                    return companyRepository.save(company);
                }).orElseThrow(() -> new RuntimeException("Company not found with id " + id));
    }
}

