package com.abcbank.ekyc.service.interface;

import com.abcbank.ekyc.dto.request.BiometricRequest;
import com.abcbank.ekyc.dto.request.OcrConfirmRequest;
import com.abcbank.ekyc.dto.request.OtpVerifyRequest;
import com.abcbank.ekyc.dto.request.RegisterRequest;
import com.abcbank.ekyc.dto.response.AccountCreationResponse;
import com.abcbank.ekyc.dto.response.EkycStatusResponse;
import com.abcbank.ekyc.dto.response.RegisterResponse;

public interface EkycService {
    RegisterResponse initiateEkyc(RegisterRequest request);
    EkycStatusResponse verifyOtp(OtpVerifyRequest request);
    EkycStatusResponse confirmOcrData(OcrConfirmRequest request);
    AccountCreationResponse processBiometricAndActivate(BiometricRequest request);
}
