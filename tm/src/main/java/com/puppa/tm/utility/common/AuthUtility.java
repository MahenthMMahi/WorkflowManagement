package com.puppa.tm.utility.common;

import com.puppa.tm.config.security.Role;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.utility.constants.MessageConstants;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

@Component
public class AuthUtility {
    private static final Logger logger = LoggerFactory.getLogger(AuthUtility.class);


    // Use the same secret key as JwtTokenUtil
    private static final String SECRET_KEY = "tD5QxL3D8Ko78Kvj+Z2sx12dL94+mB/V2lHhRZ5zXHk=";
    private final Key key = new SecretKeySpec(Base64.getDecoder().decode(SECRET_KEY), SignatureAlgorithm.HS256.getJcaName());
//    private final Key key = new SecretKeySpec(SECRET_KEY.getBytes(), SignatureAlgorithm.HS256.getJcaName());


    /**
     * Extracts user information from the JWT token.
     */
    public User extractUserFromToken(String token) {
        try {
            // Parse the token and extract claims
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Create a User object and populate it with claims
            User user = new User();

            // Check and set user_id
            if (claims.get("userId") == null) {
                logger.error("Missing claim: user_id");
                throw new IllegalArgumentException("Missing claim: user_id");
            }
            user.setId(Long.valueOf(claims.get("userId").toString()));

            // Check and set username
            if (claims.getSubject() == null) {
                logger.error("Missing claim: subject (username)");
                throw new IllegalArgumentException("Missing claim: subject (username)");
            }
            user.setUsername(claims.getSubject());

            // Check and set email
            if (claims.get("email") == null) {
                logger.error("Missing claim: email");
                throw new IllegalArgumentException("Missing claim: email");
            }
            user.setEmail(claims.get("email").toString());

            // Check and set firstName
            if (claims.get("firstName") == null) {
                logger.error("Missing claim: firstName");
                throw new IllegalArgumentException("Missing claim: firstName");
            }
            user.setFirstName(claims.get("firstName").toString());

            // Check and set lastName
            if (claims.get("lastName") == null) {
                logger.error("Missing claim: lastName");
                throw new IllegalArgumentException("Missing claim: lastName");
            }
            user.setLastName(claims.get("lastName").toString());

            // Check and set companyId
            if (claims.get("companyId") == null) {
                logger.error("Missing claim: company_id");
                throw new IllegalArgumentException("Missing claim: company_id");
            }
            user.setCompanyId(Long.valueOf(claims.get("companyId").toString()));

//            // Check and set role
//            if (claims.get("role") == null) {
//                logger.error("Missing claim: role");
//                throw new IllegalArgumentException("Missing claim: role");
//            }
//            user.setRole(Role.valueOf(claims.get("role").toString()));

            return user;
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
            throw new IllegalArgumentException("JWT token is expired");
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
            throw new IllegalArgumentException("JWT token is unsupported");
        } catch (MalformedJwtException e) {
            logger.error("JWT token is malformed: {}", e.getMessage());
            throw new IllegalArgumentException("JWT token is malformed");
        } catch (SignatureException e) {
            logger.error("JWT token signature validation failed: {}", e.getMessage());
            throw new IllegalArgumentException("JWT token signature validation failed");
        } catch (IllegalArgumentException e) {
            logger.error("JWT token is invalid: {}", e.getMessage());
            throw new IllegalArgumentException("JWT token is invalid");
        }
    }

    /**
     * Extracts the JWT token from the Authorization header.
     */
    public String extractTokenFromRequest(final HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid or missing Authorization header");
        }
        return authorizationHeader.substring("Bearer ".length());
    }

    public Long extractUserIdFromToken(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        if (claims.get("userId") == null) {
            throw new IllegalArgumentException("Missing claim: userId");
        }
        return Long.valueOf(claims.get("userId").toString());
    }

}