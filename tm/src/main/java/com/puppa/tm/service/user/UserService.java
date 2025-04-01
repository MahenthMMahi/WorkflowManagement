package com.puppa.tm.service.user;

import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(final UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(12);
    }

    /**
     * Retrieve all non-deleted users.
     */
    public List<User> getAllUsers(final Long companyId) {
        return userRepository.findByIsDeletedFalseAndCompanyId(companyId);
    }

    /**
     * Retrieve a single non-deleted user by its ID.
     */
    public Optional<User> getUserById(final Long id, final Long companyId) {
        return userRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId);
    }

    /**
     * Create a new user with an encrypted password.
     */
    public User createUser(final UserCreateUpdateRequest request, final Long companyId) {
        // Validate the company ID
        Validator.validateCompany(companyId);


        boolean passwordNeededFlag = true;
        // Validate the user request fields
        Validator.validateUserRequest(request, passwordNeededFlag);

        // Check if the user already exists
        Validator.validateUserUniqueness(request.getUsername(), request.getEmail(), companyId);

        // Validate workflows
        Validator.validateWorkflows(request.getWorkflows(), companyId);

        // Encrypt the password
        String encryptedPassword = passwordEncoder.encode(request.getPassword());

        // Create a new user entity
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encryptedPassword);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setCompanyId(companyId);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setRole(request.getRole());
        user.setWorkflows(request.getWorkflows());
        user.setDeleted(false);

        return userRepository.save(user);
    }

    /**
     * Update an existing user.
     */
    public User updateUser(final Long companyId, final Long userId, final UserCreateUpdateRequest request) {
        // Validate the company ID
        Validator.validateCompany(companyId);

        // Validate if the user exists
        Validator.validateUserExistence(userId, companyId);

        boolean passwordNeededFlag = request.getPassword() != null && !request.getPassword().isBlank();

        // Validate the user request fields
        Validator.validateUserRequest(request, passwordNeededFlag);

        // Validate workflows
        Validator.validateWorkflows(request.getWorkflows(), companyId);

        User user = userRepository.findByIdAndIsDeletedFalseAndCompanyId(userId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

        // Update user details
        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setUpdatedAt(LocalDateTime.now());

        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Update role if provided
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        // Update workflows if provided
        if (request.getWorkflows() != null) {
            user.setWorkflows(request.getWorkflows());
        }

        return userRepository.save(user);
    }

    /**
     * Soft-delete a user by setting its `isDeleted` flag to true.
     */
    public User deleteUser(final Long companyId, final Long userId) {
        // Validate the company ID
        Validator.validateCompany(companyId);

        // Validate if the user exists
        Validator.validateUserExistence(userId, companyId);
        User user = userRepository.findByIdAndIsDeletedFalseAndCompanyId(userId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

        user.setDeleted(true);
        return userRepository.save(user);
    }
}
