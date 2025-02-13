package com.puppa.tm.utility;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class JwtTokenUtil {

    // Use the same secret key as AuthUtility
    private static final String SECRET_KEY = "tD5QxL3D8Ko78Kvj+Z2sx12dL94+mB/V2lHhRZ5zXHk=";
    private final Key key = new SecretKeySpec(Base64.getDecoder().decode(SECRET_KEY), SignatureAlgorithm.HS256.getJcaName());
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 1 day

    // Generate the JWT Token
    public String generateToken(String username, Map<String, Object> claims, List<String> roles) {
        // Set roles as a list in the claims
        claims.put("roles", roles);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username) // Set the subject to the username
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 1 day expiration
                .signWith(key) // Signing with the key
                .compact();
    }

    // Validate the JWT Token and return claims
    public Claims validateToken(String token) {
        try {
            // Validate the token using the correct signing key (HS256 in this case)
            return Jwts.parser()
                    .setSigningKey(key)
                    .parseClaimsJws(token) // Parsing and validating JWT
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new IllegalArgumentException("JWT token is expired");
        } catch (UnsupportedJwtException e) {
            throw new IllegalArgumentException("JWT token is unsupported");
        } catch (MalformedJwtException e) {
            throw new IllegalArgumentException("Invalid JWT token format");
        } catch (SignatureException e) {
            throw new IllegalArgumentException("JWT signature validation failed");
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT token");
        }
    }

    // Extract the username from the token
    public String extractUsername(String token) {
        return validateToken(token).getSubject();
    }

    // Extract roles from the token
    public List<String> extractRoles(String token) {
        Claims claims = validateToken(token);
        return claims.get("roles", List.class); // Ensure it returns a list of roles
    }
}
