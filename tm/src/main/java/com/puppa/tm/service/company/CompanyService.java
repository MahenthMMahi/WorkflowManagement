package com.puppa.tm.service.company;

import com.puppa.tm.dto.company.CompanyRequest;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    @Autowired
    public CompanyService(final CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted companies.
     */
    public List<Company> getAllCompanies() {
        return companyRepository.findByIsDeletedFalse();
    }

    /**
     * Retrieve a single non-deleted company by ID.
     */
    public Optional<Company> getCompanyById(final Long id) {
        return companyRepository.findByIdAndIsDeletedFalse(id);
    }

    /**
     * Create a new company.
     */
    public Company createCompany(final CompanyRequest companyRequest) {
        Company company = new Company();
        company.setName(companyRequest.getName());
        company.setAddress(companyRequest.getAddress());
        company.setEmail(companyRequest.getEmail());
        company.setPhone(companyRequest.getPhone());
        return companyRepository.save(company);
    }

    /**
     * Update an existing company.
     */
    public Company updateCompany(final Long id, final CompanyRequest companyRequest) {
        Company company = companyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        company.setName(companyRequest.getName());
        company.setAddress(companyRequest.getAddress());
        company.setEmail(companyRequest.getEmail());
        company.setPhone(companyRequest.getPhone());

        return companyRepository.save(company);
    }

    /**
     * Soft-delete a company.
     */
    public Company deleteCompany(final Long id) {
        Company company = companyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        company.setIsDeleted(true);
        return companyRepository.save(company);
    }
}
