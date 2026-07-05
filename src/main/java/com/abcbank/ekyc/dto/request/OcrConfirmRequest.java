package com.abcbank.ekyc.dto.request;

import com.abcbank.ekyc.validation.CitizenId;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class OcrConfirmRequest {
    @NotBlank(message = "Session Token không được để trống")
    private String sessionToken;

    @CitizenId
    private String citizenId;

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    private LocalDate dateOfBirth;
    private String permanentAddress;
}
