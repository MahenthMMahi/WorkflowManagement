package com.puppa.tm.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * Interceptor to enforce role-based access control for annotated methods.
 */
@Component
public class RoleBasedAccessInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod handlerMethod) {
            // Check if the method has the SecureEndpoint annotation
            SecureEndpoint annotation = handlerMethod.getMethodAnnotation(SecureEndpoint.class);

            if (annotation != null) {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                // Check if the user is authenticated
                if (authentication == null || !authentication.isAuthenticated()) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return false;
                }

                // Validate user roles against the required roles
                boolean hasRole = Arrays.stream(annotation.roles())
                        .anyMatch(role -> authentication.getAuthorities()
                                .stream()
                                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role)));

                if (!hasRole) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return false;
                }
            }
        }
        return true;
    }
}

