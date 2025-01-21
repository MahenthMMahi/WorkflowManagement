package com.puppa.tm.repository.user;

import com.puppa.tm.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find all non-deleted users within a specific company.
     */
    List<User> findByIsDeletedFalseAndCompanyId(Long companyId);

    /**
     * Find a user by ID and ensure they belong to a specific company
     * and are not marked as deleted.
     */
    Optional<User> findByIdAndIsDeletedFalseAndCompanyId(Long id, Long companyId);

    /**
     * Check if a user exists by username or email within a company
     * and is not marked as deleted.
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END " +
            "FROM User u WHERE (u.username = :username OR u.email = :email) " +
            "AND u.companyId = :companyId AND u.isDeleted = false")
    boolean existsByUsernameOrEmailAndCompanyIdAndIsDeletedFalse(@Param("username") String username,
                                                                 @Param("email") String email,
                                                                 @Param("companyId") Long companyId);

    /**
     * Find a user by username and ensure they are not deleted.
     */
    Optional<User> findByUsernameAndIsDeletedFalse(String username);

    /**
     * Find a user by username or email and ensure they are not deleted.
     */
    @Query("SELECT u FROM User u WHERE u.companyId = :companyId AND (u.username = :username OR u.email = :email)")
    Optional<User> findUser(@Param("companyId") Long companyId, @Param("username") String username, @Param("email") String email);


    boolean existsByUsernameAndCompanyId(String username, Long companyId);

    boolean existsByEmailAndCompanyId(String email, Long companyId);

}
