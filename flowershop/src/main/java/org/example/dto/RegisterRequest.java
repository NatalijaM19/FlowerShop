package org.example.dto;

import jakarta.validation.constraints.*;
public record RegisterRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Size(min = 3, max = 20, message = "Korisničko ime mora imati između 3 i 20 karaktera")
        String username,
        @Email @NotBlank String email,
        @NotBlank(message = "Lozinka je obavezna")
        @Size(min = 6, message = "Lozinka mora imati najmanje 6 karaktera")
        String password
) {}