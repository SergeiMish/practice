package org.example.model.dto;

import org.example.model.Role;

public record CreateUserRequest(
        String username,
        String password,
        Role role
) {}