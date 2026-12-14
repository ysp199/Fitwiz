package com.fitwiz.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequestDto {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Keycloak ID is required")
    private String keycloakId;

    @NotBlank(message = "First name is required")
    private String firstName;
    private String lastName;
}
