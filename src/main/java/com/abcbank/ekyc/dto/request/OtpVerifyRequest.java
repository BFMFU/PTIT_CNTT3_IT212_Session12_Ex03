package com.abcbank.ekyc.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @NotBlank(message = "Session Token không được để trống")
    private String sessionToken;

    @NotBlank(message = "OTP không được để trống")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP phải bao gồm 6 chữ số")
    private String otpCode;
}
