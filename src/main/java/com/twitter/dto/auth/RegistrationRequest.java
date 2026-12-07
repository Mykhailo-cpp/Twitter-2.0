package com.twitter.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistrationRequest {

    @NotBlank(message = "Choose a username")
    @Size(min = 3, max = 30, message = "Use 3 to 30 characters")
    @Pattern(regexp = "^[A-Za-z0-9_]*$", message = "Use only letters, digits and underscores")
    private String username;

    @Size(max = 50, message = "Use at most 50 characters")
    private String displayName;

    @NotBlank(message = "Enter your email")
    @Email(message = "Enter a valid email address")
    @Size(max = 255, message = "Use at most 255 characters")
    private String email;

    @NotBlank(message = "Choose a password")
    @Size(min = 8, max = 72, message = "Use 8 to 72 characters")
    private String password;
}
