package com.alves.picpay.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank String cpf,
        @NotBlank @Email String email,
        @NotBlank String password
        ) {
}
