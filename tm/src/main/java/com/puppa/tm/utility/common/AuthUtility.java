package com.puppa.tm.utility.common;

import com.puppa.tm.config.security.Role;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.utility.constants.MessageConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

@Component
public class AuthUtility {

    private static final String SECRET_KEY = "tD5QxL3D8Ko78Kvj+Z2sx12dL94+mB/V2lHhRZ5zXHk=";
    private final Key key = new SecretKeySpec(SECRET_KEY.getBytes(), SignatureAlgorithm.HS256.getJcaName());

    /**
     * Extracts user information from the JWT token.
     */
    public User extractUserFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody();

            User user = new User();
            user.setId(Long.valueOf(claims.get("user_id").toString()));
            user.setUsername(claims.getSubject());
            user.setEmail(claims.get("email").toString());
            user.setFirstName(claims.get("firstName").toString());
            user.setLastName(claims.get("lastName").toString());
            user.setCompanyId(Long.valueOf(claims.get("company_id").toString()));
            user.setRole(Role.valueOf(claims.get("role").toString()));
            return user;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT token", e);
        }
    }

    /**
     * Checks if the user has the required role.
     */
    public boolean hasRole(User user, String requiredRole) {
        if (user == null || user.getRole() == null) {
            throw new IllegalArgumentException(MessageConstants.UNAUTHORIZED_ACCESS);
        }
        return user.getRole().equalsIgnoreCase(requiredRole);
    }

    /**
     * Validates if the user has one of the required roles.
     */
    public boolean hasAnyRole(User user, String... requiredRoles) {
        if (user == null || user.getRole() == null) {
            throw new IllegalArgumentException(MessageConstants.UNAUTHORIZED_ACCESS);
        }
        for (String role : requiredRoles) {
            if (user.getRole().equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }
}
