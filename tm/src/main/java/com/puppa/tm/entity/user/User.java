package com.puppa.tm.entity.user;

import com.puppa.tm.config.security.Role;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"email", "company_id", "username"}) // Ensure email is unique per company
})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username; // Removed unique=true

    @Column(nullable = false)
    private String email; // Removed unique=true

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private Long companyId;

    @ElementCollection
    @CollectionTable(name = "user_workflows", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "workflow")
    private List<Long> workflows;

    @Column(nullable = false)
    private boolean isDeleted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
