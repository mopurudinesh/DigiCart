package com.digicart.auth.security;

import com.digicart.auth.model.UserRole;

public record AuthenticatedUser(long id, String firstName, String lastName, String email, UserRole role, String jwtId) {
}
