package com.abcbank.ekyc.controller;

import com.abcbank.ekyc.dto.request.BiometricRequest;
import com.abcbank.ekyc.dto.request.OcrConfirmRequest;
import com.abcbank.ekyc.dto.request.OtpVerifyRequest;
import com.abcbank.ekyc.dto.request.RegisterRequest;
import com.abcbank.ekyc.dto.response.AccountCreationResponse;
import com.abcbank.ekyc.dto.response.ApiResponse;
import com.abcbank.ekyc.dto.response.EkycStatusResponse;
import com.abcbank.ekyc.dto.response.RegisterResponse;
import com.abcbank.ekyc.service.interface.EkycService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ekyc")
@RequiredArgsConstructor
public class EkycController {

    private final EkycService ekycService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse data = ekycService.initiateEkyc(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Khởi tạo phiên eKYC thành công", data));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<EkycStatusResponse>> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        EkycStatusResponse data = ekycService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Xác thực OTP thành công", data));
    }

    @PostMapping("/confirm-ocr")
    public ResponseEntity<ApiResponse<EkycStatusResponse>> confirmOcr(@Valid @RequestBody OcrConfirmRequest request) {
        EkycStatusResponse data = ekycService.confirmOcrData(request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin định danh thành công", data));
    }

    @PostMapping("/process-biometric")
    public ResponseEntity<ApiResponse<AccountCreationResponse>> processBiometric(@Valid @RequestBody BiometricRequest request) {
        AccountCreationResponse data = ekycService.processBiometricAndActivate(request);
        return ResponseEntity.ok(ApiResponse.success("Xử lý sinh trắc học hoàn tất", data));
    }
}
