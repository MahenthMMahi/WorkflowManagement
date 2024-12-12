package com.puppa.tm.controller.company;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.company.CompanyRequest;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.service.company.CompanyService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/company/")
public class CompanyController {
    private final CompanyService companyService;

    @Autowired
    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Company>>> getAllCompanies() {
        try {
            List<Company> companies = companyService.getAllCompanies();
            return ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.COMPANY_FETCH_SUCCESS, companies
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.COMPANY_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Company>> getCompanyById(@PathVariable final Long id) {
        try {
            return companyService.getCompanyById(id)
                    .map(company -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.COMPANY_FOUND, company
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                                    false, MessageConstants.COMPANY_NOT_FOUND, null
                            ), HttpStatus.NOT_FOUND)
                    );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Company>> createCompany(@RequestBody final CompanyRequest companyRequest) {
        try {
            Company createdCompany = companyService.createCompany(companyRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.COMPANY_CREATE_SUCCESS, createdCompany
            ), HttpStatus.CREATED
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.COMPANY_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Company>> updateCompany(@PathVariable final Long id,
                                                              @RequestBody final CompanyRequest companyRequest) {
        try {
            Company updatedCompany = companyService.updateCompany(id, companyRequest);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, MessageConstants.COMPANY_UPDATE_SUCCESS, updatedCompany
                    )
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.COMPANY_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Company>> deleteCompany(@PathVariable final Long id) {
        try {
            Company deletedCompany = companyService.deleteCompany(id);
            return ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.COMPANY_DELETE_SUCCESS, deletedCompany
                    )
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.COMPANY_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}
