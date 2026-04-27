package com.puppa.tm.config.security;

public enum Role {
    ADMIN, USER, SUPERVISOR, ASSIGNEE;

    /**
     * Compares the provided role string (case-insensitive) with the enum name.
     *
     * @param requiredRole the role string to compare
     * @return true if the role matches (ignoring case), false otherwise
     */
    public boolean equalsIgnoreCase(String requiredRole) {
        if (requiredRole == null) {
            return false;
        }
        return this.name().equalsIgnoreCase(requiredRole);
    }
}
