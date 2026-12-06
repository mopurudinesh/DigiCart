package com.digicart.auth.dto;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;

public record UserResponse(long id, String firstName, String lastName, String email, UserRole role) {
    public static UserResponse from(UserAccount user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole());
    }
}
