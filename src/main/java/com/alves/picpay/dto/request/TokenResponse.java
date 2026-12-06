package com.alves.picpay.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TokenResponse(
        @NotBlank String accessToken
){
}
