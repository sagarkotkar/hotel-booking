package com.sagar.hotelbooking.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for {@code POST /api/auth/register}.
 *
 * <p>There is deliberately no {@code role} field: callers cannot make themselves admins.
 *
 * @param username desired login name; must not be blank and must be unique
 * @param password plain-text password, at least 6 characters; hashed with BCrypt before storage
 */
public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Size(min = 6) String password) { }
