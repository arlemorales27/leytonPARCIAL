package com.parcial.leytonpar.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

public class UserDTO {
    @Data
    public static class Request {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 80, message = "Username must be between 3 and 80 characters")
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Email is invalid")
        private String email;

        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        private String password;

        private Set<String> roles;
    }

    @Data
    public static class Response {
        private Long id;
        private String username;
        private String email;
        private Set<String> roles;
        private LocalDateTime createdAt;
    }
}
