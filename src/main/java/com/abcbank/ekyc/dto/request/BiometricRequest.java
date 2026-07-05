package com.abcbank.ekyc.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BiometricRequest {
    @NotBlank(message = "Session Token không được để trống")
    private String sessionToken;

    @NotBlank(message = "URL Video thực thể sống không được để trống")
    private String livenessVideoUrl;
}
