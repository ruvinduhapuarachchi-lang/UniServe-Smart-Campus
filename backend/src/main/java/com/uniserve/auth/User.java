package com.uniserve.auth;

// The logged-in user, without the password
public record User(int userId, String fullName, String email, String role, boolean active) {
}
