package com.puppa.tm.service.company;

import com.puppa.tm.entity.company.Company;
import com.puppa.tm.repository.CompanyRepository;
import com.puppa.tm.utility.constants.MessageConstants;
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
    public Optional<Company> getCompanyById(Long id) {
        // Use the repository method to ensure isDeleted is false
        return companyRepository.findByIdAndIsDeletedFalse(id);
    }

    public Company createCompany(final Company company) {
        return companyRepository.save(company);
    }

    // Update company details
    public Company updateCompany(Long id, Company companyDetails) throws IllegalArgumentException {
        Optional<Company> optionalCompany = companyRepository.findByIdAndIsDeletedFalse(id);
        if (optionalCompany.isEmpty()) {
            throw new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND);
        }

        Company company = optionalCompany.get();
        company.setName(companyDetails.getName());
        company.setAddress(companyDetails.getAddress());
        company.setEmail(companyDetails.getEmail());
        company.setPhone(companyDetails.getPhone());

        return companyRepository.save(company);
    }

    // Soft-delete a company
    public Company deleteCompany(Long id) throws IllegalArgumentException {
        Optional<Company> optionalCompany = companyRepository.findByIdAndIsDeletedFalse(id);
        if (optionalCompany.isEmpty()) {
            throw new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND);
        }

        Company company = optionalCompany.get();
        company.setIsDeleted(true); // Soft-delete by setting isDeleted to true
        return companyRepository.save(company);
    }
}

