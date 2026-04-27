package com.puppa.tm.entity.assignee;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.utility.assignee.AssigneeStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

@Data
@Entity
@Table(name = "assignees")
public class Assignee implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private String phone;

    private String gender;

    @ManyToOne
    @JoinColumn(name = "home_location", nullable = false) 
    private Area homeLocation;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false) 
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssigneeStatus status = AssigneeStatus.OFF_DUTY; 

    @Column(nullable = false)
    private Integer workLoadIndex = 0; 

    private Boolean forcePasswordChange = false;

    private LocalDateTime lastLoginAt;

    private Integer failedLoginAttempts = 0;

    private Boolean accountLocked = false;

    @Column(nullable = false)
    private Boolean active = true;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted = false;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_ASSIGNEE"));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active && !isDeleted;
    }
}
