package com.uniserve.maintenance.integration;

import com.uniserve.maintenance.ApiException;
import org.springframework.http.HttpStatus;

import java.util.Arrays;

public record CurrentUser(String userId, Role role) {

    public static CurrentUser of(String userId, String roleName) {
        Role role = Arrays.stream(Role.values())
                .filter(r -> r.name().equals(roleName)).findFirst().orElse(null);
        if (userId == null || userId.isBlank() || role == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in.");
        }
        return new CurrentUser(userId, role);
    }

    public void require(Role... allowed) {
        if (!Arrays.asList(allowed).contains(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to do this.");
        }
    }
}
